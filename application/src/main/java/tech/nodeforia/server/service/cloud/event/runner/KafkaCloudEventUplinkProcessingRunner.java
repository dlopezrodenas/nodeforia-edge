// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.event.runner;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import tech.nodeforia.common.util.ThingsBoardThreadFactory;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.util.ProtoUtils;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCloudEventMsg;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.common.consumer.QueueConsumerManager;
import tech.nodeforia.server.queue.provider.TbCloudEventQueueFactory;
import tech.nodeforia.server.queue.settings.TbQueueCloudEventSettings;
import tech.nodeforia.server.queue.settings.TbQueueCloudEventTSSettings;
import tech.nodeforia.server.service.cloud.event.sender.GrpcCloudEventUplinkSender;
import tech.nodeforia.server.service.cloud.info.EdgeInfoHolder;
import tech.nodeforia.server.service.cloud.rpc.CloudEventStorageSettings;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnExpression("'${queue.type:null}'=='kafka'")
public class KafkaCloudEventUplinkProcessingRunner implements CloudEventUplinkProcessingRunner {

    private final TbQueueCloudEventTSSettings tbQueueCloudEventTSSettings;
    private final TbQueueCloudEventSettings tbQueueCloudEventSettings;
    private final CloudEventStorageSettings cloudEventStorageSettings;
    private final TbCloudEventQueueFactory tbCloudEventQueueProvider;
    private final GrpcCloudEventUplinkSender cloudEventUplinkSender;
    private final EdgeInfoHolder edgeInfo;

    private QueueConsumerManager<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>> consumer;
    private QueueConsumerManager<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>> tsConsumer;

    private ExecutorService consumerExecutor;
    private ExecutorService tsConsumerExecutor;

    @Override
    public void init() {
        if (consumer == null) {
            this.consumerExecutor = Executors.newSingleThreadExecutor(ThingsBoardThreadFactory.forName("cloud-event-consumer"));
            this.consumer = QueueConsumerManager.<TbProtoQueueMsg<ToCloudEventMsg>>builder()
                    .name("TB Cloud Events")
                    .msgPackProcessor(this::processUplinkMessages)
                    .pollInterval(tbQueueCloudEventSettings.getPollInterval())
                    .consumerCreator(tbCloudEventQueueProvider::createCloudEventMsgConsumer)
                    .consumerExecutor(consumerExecutor)
                    .threadPrefix("cloud-events")
                    .readinessCheck(this::isReadyToProcessGeneralEvents)
                    .build();
            consumer.subscribe();
            consumer.launch();
        }
        if (tsConsumer == null) {
            this.tsConsumerExecutor = Executors.newSingleThreadExecutor(ThingsBoardThreadFactory.forName("ts-cloud-event-consumer"));
            this.tsConsumer = QueueConsumerManager.<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>>builder()
                    .name("TB TS Cloud Events")
                    .msgPackProcessor(this::processTsUplinkMessages)
                    .pollInterval(tbQueueCloudEventTSSettings.getPollInterval())
                    .consumerCreator(tbCloudEventQueueProvider::createCloudEventTSMsgConsumer)
                    .consumerExecutor(tsConsumerExecutor)
                    .threadPrefix("ts-cloud-events")
                    .readinessCheck(this::isReadyToProcessTsEvents)
                    .build();
            tsConsumer.subscribe();
            tsConsumer.launch();
        }
    }

    @Override
    @PreDestroy
    public void shutdown() {
        if (consumer != null) {
            consumer.stop();
            consumer = null;
            consumerExecutor.shutdown();
        }

        if (tsConsumer != null) {
            tsConsumer.stop();
            tsConsumer = null;
            tsConsumerExecutor.shutdown();
        }
    }

    private void processUplinkMessages(List<TbProtoQueueMsg<ToCloudEventMsg>> msgs,
                                       TbQueueConsumer<TbProtoQueueMsg<ToCloudEventMsg>> consumer) {
        boolean isProcessed = false;
        int attempt = 1;
        do {
            log.trace("[{}] Trying to process general uplink messages, attempt: {}", edgeInfo.getTenantId(), attempt++);

            if (canProcessGeneralMessages()) {
                edgeInfo.setGeneralProcessInProgress(true);
                isProcessed = doProcessMessages(msgs, consumer, true);
                edgeInfo.setGeneralProcessInProgress(false);
            } else {
                log.debug("[{}] Waiting: initialized={}, syncInProgress={}", edgeInfo.getTenantId(), edgeInfo.isInitialized(), edgeInfo.isSyncInProgress());
            }

            if (!isProcessed) {
                sleep();
            }
        } while (!isProcessed && !consumer.isStopped());
    }

    private void processTsUplinkMessages(List<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>> msgs,
                                         TbQueueConsumer<TbProtoQueueMsg<ToCloudEventMsg>> consumer) {
        boolean isProcessed = false;

        do {
            log.trace("[{}] Trying to process TS uplink messages", edgeInfo.getTenantId());

            if (canProcessTsMessages()) {
                isProcessed = doProcessMessages(msgs, consumer, false);
            } else {
                log.debug("[{}] Waiting: initialized={}, syncInProgress={}, generalInProgress={}",
                        edgeInfo.getTenantId(), edgeInfo.isInitialized(), edgeInfo.isSyncInProgress(), edgeInfo.isGeneralProcessInProgress());
            }

            if (!isProcessed) {
                sleep();
            }
        } while (!isProcessed && !consumer.isStopped());
    }

    // Readiness gates so the cloud-event consumers pause polling (instead of polling and risking event loss/interruption)
    // while a full sync is in progress. Mirrors the edge-event consumer gate in KafkaEdgeGrpcSession.
    private boolean isReadyToProcessGeneralEvents() {
        return edgeInfo.isInitialized() && !edgeInfo.isSyncInProgress();
    }

    private boolean isReadyToProcessTsEvents() {
        return edgeInfo.isInitialized() && !edgeInfo.isSyncInProgress() && !edgeInfo.isGeneralProcessInProgress();
    }

    private void sleep() {
        try {
            Thread.sleep(cloudEventStorageSettings.getNoRecordsSleepInterval());
        } catch (InterruptedException interruptedException) {
            log.trace("Interrupted while waiting to retry uplink processing", interruptedException);
        }
    }

    private boolean doProcessMessages(List<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>> msgs,
                                      TbQueueConsumer<TbProtoQueueMsg<TransportProtos.ToCloudEventMsg>> consumer,
                                      boolean isGeneralMsg) {
        List<CloudEvent> cloudEvents = convertQueueMsgsToCloudEvents(msgs);
        boolean isInterrupted;
        try {
            isInterrupted = cloudEventUplinkSender.sendCloudEvents(cloudEvents, isGeneralMsg).get();
        } catch (Exception e) {
            log.error("Failed to process all uplink messages", e);
            return false;
        }
        if (isInterrupted) {
            log.warn("[{}] Send uplink messages task was interrupted", edgeInfo.getTenantId());
            return false;
        } else {
            consumer.commit();
            log.trace("[{}] Successfully processed {} uplink messages (type={})", edgeInfo.getTenantId(), cloudEvents.size(), isGeneralMsg ? "GENERAL" : "TS");
            return true;
        }
    }

    private List<CloudEvent> convertQueueMsgsToCloudEvents(List<TbProtoQueueMsg<ToCloudEventMsg>> msgs) {
        return msgs.stream()
                .map(msg -> ProtoUtils.fromProto(msg.getValue().getCloudEventMsg()))
                .toList();
    }

    private boolean canProcessTsMessages() {
        return edgeInfo.isInitialized() && !edgeInfo.isSyncInProgress() && !edgeInfo.isGeneralProcessInProgress();
    }

    private boolean canProcessGeneralMessages() {
        return edgeInfo.isInitialized() && !edgeInfo.isSyncInProgress();
    }

}
