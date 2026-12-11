// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf;

import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.exception.CalculatedFieldStateException;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldMsg;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.common.consumer.PartitionedQueueConsumerManager;
import tech.nodeforia.server.queue.discovery.QueueKey;
import tech.nodeforia.server.service.cf.ctx.CalculatedFieldEntityCtxId;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldState;

import java.util.Set;

public interface CalculatedFieldStateService {

    void init(PartitionedQueueConsumerManager<TbProtoQueueMsg<ToCalculatedFieldMsg>> eventConsumer);

    void persistState(CalculatedFieldEntityCtxId stateId, CalculatedFieldState state, TbCallback callback) throws CalculatedFieldStateException;

    void deleteState(CalculatedFieldEntityCtxId stateId, TbCallback callback);

    void restore(QueueKey queueKey, Set<TopicPartitionInfo> partitions);

    void delete(Set<TopicPartitionInfo> partitions);

    Set<TopicPartitionInfo> getPartitions();

    void stop();

}
