// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.state;

import tech.nodeforia.server.common.data.ObjectType;
import tech.nodeforia.server.common.data.edqs.EdqsEventType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdqsMsg;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.common.consumer.PartitionedQueueConsumerManager;

import java.util.List;
import java.util.Set;

public interface EdqsStateService {

    void init(PartitionedQueueConsumerManager<TbProtoQueueMsg<ToEdqsMsg>> eventConsumer, List<PartitionedQueueConsumerManager<?>> otherConsumers);

    void process(Set<TopicPartitionInfo> partitions);

    void save(TenantId tenantId, ObjectType type, String key, EdqsEventType eventType, ToEdqsMsg msg);

    boolean isReady();

    void stop();

}
