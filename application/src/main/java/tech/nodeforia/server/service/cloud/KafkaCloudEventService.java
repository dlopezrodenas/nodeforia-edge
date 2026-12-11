// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.SettableFuture;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.TimePageLink;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.common.util.ProtoUtils;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.dao.edge.stats.CloudStatsCounterService;
import tech.nodeforia.server.dao.edge.stats.CloudStatsKey;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.queue.TbQueueCallback;
import tech.nodeforia.server.queue.TbQueueMsgMetadata;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.provider.TbCloudEventProvider;

import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static tech.nodeforia.server.gen.transport.TransportProtos.ToCloudEventMsg;

@Slf4j
@Service
@Primary
@AllArgsConstructor
@ConditionalOnExpression("'${queue.type:null}'=='kafka'")
public class KafkaCloudEventService implements CloudEventService {

    private final CloudStatsCounterService statsCounterService;
    private final TbCloudEventProvider tbCloudEventProvider;
    private final DataValidator<CloudEvent> cloudEventValidator;

    @Override
    public void saveCloudEvent(TenantId tenantId, CloudEventType cloudEventType,
                               EdgeEventActionType cloudEventAction, EntityId entityId,
                               JsonNode entityBody) throws ExecutionException, InterruptedException {
        saveCloudEventAsync(tenantId, cloudEventType, cloudEventAction, entityId, entityBody).get();
    }

    @Override
    public ListenableFuture<Void> saveCloudEventAsync(TenantId tenantId, CloudEventType cloudEventType,
                                                      EdgeEventActionType cloudEventAction, EntityId entityId,
                                                      JsonNode entityBody) {
        CloudEvent cloudEvent = new CloudEvent(
                tenantId,
                cloudEventAction,
                entityId != null ? entityId.getId() : null,
                cloudEventType,
                entityBody
        );
        return saveAsync(cloudEvent);
    }

    @Override
    public ListenableFuture<Void> saveAsync(CloudEvent cloudEvent) {
        return saveCloudEventToTopic(cloudEvent, tbCloudEventProvider.getCloudEventMsgProducer());
    }

    @Override
    public ListenableFuture<Void> saveTsKvAsync(CloudEvent cloudEvent) {
        return saveCloudEventToTopic(cloudEvent, tbCloudEventProvider.getCloudEventTSMsgProducer());
    }

    private ListenableFuture<Void> saveCloudEventToTopic(CloudEvent cloudEvent, TbQueueProducer<TbProtoQueueMsg<ToCloudEventMsg>> producer) {
        cloudEventValidator.validate(cloudEvent, CloudEvent::getTenantId);
        log.trace("Save cloud event {}", cloudEvent);
        SettableFuture<Void> futureToSet = SettableFuture.create();
        saveCloudEventToTopic(cloudEvent, producer, new TbQueueCallback() {
            @Override
            public void onSuccess(TbQueueMsgMetadata metadata) {
                statsCounterService.recordEvent(CloudStatsKey.UPLINK_MSGS_ADDED, cloudEvent.getTenantId(), 1);
                futureToSet.set(null);
            }

            @Override
            public void onFailure(Throwable t) {
                log.error("Failed to send cloud event", t);
                futureToSet.setException(t);
            }
        });
        return futureToSet;
    }

    private void saveCloudEventToTopic(CloudEvent cloudEvent, TbQueueProducer<TbProtoQueueMsg<ToCloudEventMsg>> producer, TbQueueCallback callback) {
        TopicPartitionInfo tpi = TopicPartitionInfo.builder().topic(producer.getDefaultTopic()).build();

        ToCloudEventMsg toCloudEventMsg = ToCloudEventMsg.newBuilder()
                .setCloudEventMsg(ProtoUtils.toProto(cloudEvent))
                .build();

        producer.send(tpi, new TbProtoQueueMsg<>(UUID.randomUUID(), toCloudEventMsg), callback);
    }

    @Override
    public PageData<CloudEvent> findCloudEvents(TenantId tenantId, Long seqIdStart, Long seqIdEnd, TimePageLink pageLink) {
        throw new RuntimeException("Not implemented!");
    }

    @Override
    public PageData<CloudEvent> findTsKvCloudEvents(TenantId tenantId, Long seqIdStart, Long seqIdEnd, TimePageLink pageLink) {
        throw new RuntimeException("Not implemented!");
    }

}
