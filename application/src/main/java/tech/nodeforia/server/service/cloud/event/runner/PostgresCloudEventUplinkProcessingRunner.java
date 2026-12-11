// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.event.runner;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import tech.nodeforia.common.util.ThingsBoardThreadFactory;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.kv.AttributeKvEntry;
import tech.nodeforia.server.common.data.page.TimePageLink;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.service.cloud.CloudEventFinder;
import tech.nodeforia.server.service.cloud.event.postgres.BasePostgresCloudEventUplinkBatchDispatcher;
import tech.nodeforia.server.service.cloud.event.postgres.PostgresCloudEventUplinkRetriever;
import tech.nodeforia.server.service.cloud.info.EdgeInfoHolder;
import tech.nodeforia.server.service.cloud.rpc.CloudEventStorageSettings;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static tech.nodeforia.server.common.data.edge.EdgeConstants.QUEUE_SEQ_ID_OFFSET_ATTR_KEY;
import static tech.nodeforia.server.common.data.edge.EdgeConstants.QUEUE_START_TS_ATTR_KEY;
import static tech.nodeforia.server.common.data.edge.EdgeConstants.QUEUE_TS_KV_SEQ_ID_OFFSET_ATTR_KEY;
import static tech.nodeforia.server.common.data.edge.EdgeConstants.QUEUE_TS_KV_START_TS_ATTR_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnExpression("'${queue.type:null}'!='kafka'")
public class PostgresCloudEventUplinkProcessingRunner implements CloudEventUplinkProcessingRunner {

    private final BasePostgresCloudEventUplinkBatchDispatcher cloudEventUplinkBatchDispatcher;
    private final PostgresCloudEventUplinkRetriever cloudEventUplinkRetriever;
    private final DbCallbackExecutorService dbCallbackExecutorService;
    private final CloudEventStorageSettings cloudEventStorageSettings;
    private final CloudEventService cloudEventService;
    private final AttributesService attributesService;
    private final EdgeInfoHolder edgeInfo;

    private ExecutorService executor;
    private ExecutorService tsExecutor;

    @Override
    public void init() {
        if (executor == null) {
            executor = Executors.newSingleThreadExecutor(ThingsBoardThreadFactory.forName("postgres-cloud-manager"));
            executor.submit(() -> launchUplinkProcessing(QUEUE_START_TS_ATTR_KEY, QUEUE_SEQ_ID_OFFSET_ATTR_KEY, true,
                    cloudEventService::findCloudEvents));
        }
        if (tsExecutor == null) {
            tsExecutor = Executors.newSingleThreadExecutor(ThingsBoardThreadFactory.forName("postgres-ts-cloud-manager"));
            tsExecutor.submit(() -> launchUplinkProcessing(QUEUE_TS_KV_START_TS_ATTR_KEY, QUEUE_TS_KV_SEQ_ID_OFFSET_ATTR_KEY, false,
                    cloudEventService::findTsKvCloudEvents));
        }
    }

    @Override
    @PreDestroy
    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
            executor = null;
        }
        if (tsExecutor != null && !tsExecutor.isShutdown()) {
            tsExecutor.shutdownNow();
            tsExecutor = null;
        }
    }

    private void launchUplinkProcessing(String queueStartTsAttrKey, String queueSeqIdAttrKey, boolean isGeneralMsg, CloudEventFinder finder) {
        while (!Thread.interrupted()) {
            try {
                if (edgeInfo.isInitialized() && !edgeInfo.isSyncInProgress()) {
                    if (isGeneralMsg || !edgeInfo.isGeneralProcessInProgress()) {
                        Long queueSeqIdStart = getLongAttrByKey(edgeInfo.getTenantId(), queueSeqIdAttrKey).get();
                        TimePageLink pageLink = cloudEventUplinkRetriever.newCloudEventsAvailable(edgeInfo.getTenantId(), queueSeqIdStart, queueStartTsAttrKey, finder);

                        if (pageLink != null) {
                            cloudEventUplinkBatchDispatcher.processUplinkMessages(pageLink, queueSeqIdStart, queueStartTsAttrKey, queueSeqIdAttrKey, isGeneralMsg, finder);
                        } else {
                            log.trace("no new cloud events found for queue, isGeneralMsg = {}", isGeneralMsg);
                            sleep();
                        }
                    }
                } else {
                    TimeUnit.SECONDS.sleep(1);
                }
            } catch (Exception e) {
                log.warn("Failed to process messages handling!", e);
            }
        }
    }

    private void sleep() {
        try {
            Thread.sleep(cloudEventStorageSettings.getNoRecordsSleepInterval());
        } catch (InterruptedException e) {
            log.error("Error during sleep", e);
        }
    }

    private ListenableFuture<Long> getLongAttrByKey(TenantId tenantId, String attrKey) {
        ListenableFuture<Optional<AttributeKvEntry>> future =
                attributesService.find(tenantId, tenantId, AttributeScope.SERVER_SCOPE, attrKey);
        return Futures.transform(future, attributeKvEntryOpt -> {
            if (attributeKvEntryOpt != null && attributeKvEntryOpt.isPresent()) {
                AttributeKvEntry attributeKvEntry = attributeKvEntryOpt.get();
                return attributeKvEntry.getLongValue().isPresent() ? attributeKvEntry.getLongValue().get() : 0L;
            } else {
                return 0L;
            }
        }, dbCallbackExecutorService);
    }
}
