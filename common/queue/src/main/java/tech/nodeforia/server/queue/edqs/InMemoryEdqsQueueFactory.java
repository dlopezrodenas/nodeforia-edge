// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.edqs;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.stats.StatsFactory;
import tech.nodeforia.server.common.stats.StatsType;
import tech.nodeforia.server.gen.transport.TransportProtos.FromEdqsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdqsMsg;
import tech.nodeforia.server.queue.TbQueueAdmin;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.TbQueueHandler;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.PartitionedQueueResponseTemplate;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.memory.InMemoryStorage;
import tech.nodeforia.server.queue.memory.InMemoryTbQueueConsumer;
import tech.nodeforia.server.queue.memory.InMemoryTbQueueProducer;

@Component
@InMemoryEdqsComponent
@RequiredArgsConstructor
public class InMemoryEdqsQueueFactory implements EdqsQueueFactory {

    private final InMemoryStorage storage;
    private final EdqsConfig edqsConfig;
    private final EdqsExecutors edqsExecutors;
    private final StatsFactory statsFactory;
    private final TbQueueAdmin queueAdmin;

    @Override
    public TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsEventsConsumer() {
        return new InMemoryTbQueueConsumer<>(storage, edqsConfig.getEventsTopic());
    }

    @Override
    public TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsEventsToBackupConsumer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsStateConsumer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public TbQueueProducer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsStateProducer() {
        throw new UnsupportedOperationException();
    }

    @Override
    public PartitionedQueueResponseTemplate<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> createEdqsResponseTemplate(TbQueueHandler<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> handler) {
        TbQueueProducer<TbProtoQueueMsg<FromEdqsMsg>> responseProducer = new InMemoryTbQueueProducer<>(storage, edqsConfig.getResponsesTopic());
        return PartitionedQueueResponseTemplate.<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>>builder()
                .key("edqs")
                .handler(handler)
                .requestsTopic(edqsConfig.getRequestsTopic())
                .consumerCreator(tpi -> new InMemoryTbQueueConsumer<>(storage, edqsConfig.getRequestsTopic()))
                .responseProducer(responseProducer)
                .pollInterval(edqsConfig.getPollInterval())
                .requestTimeout(edqsConfig.getMaxRequestTimeout())
                .maxPendingRequests(edqsConfig.getMaxPendingRequests())
                .consumerExecutor(edqsExecutors.getConsumersExecutor())
                .callbackExecutor(edqsExecutors.getRequestExecutor())
                .consumerTaskExecutor(edqsExecutors.getConsumerTaskExecutor())
                .stats(statsFactory.createMessagesStats(StatsType.EDQS.getName()))
                .build();
    }

    @Override
    public TbQueueAdmin getEdqsQueueAdmin() {
        return queueAdmin;
    }

}
