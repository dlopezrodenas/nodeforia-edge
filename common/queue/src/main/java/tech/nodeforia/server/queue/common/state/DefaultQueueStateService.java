// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.common.state;

import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.queue.TbQueueMsg;
import tech.nodeforia.server.queue.common.consumer.PartitionedQueueConsumerManager;
import tech.nodeforia.server.queue.discovery.QueueKey;

import java.util.Collections;
import java.util.Set;

import static tech.nodeforia.server.common.msg.queue.TopicPartitionInfo.withTopic;

public class DefaultQueueStateService<E extends TbQueueMsg, S extends TbQueueMsg> extends QueueStateService<E, S> {

    public DefaultQueueStateService(PartitionedQueueConsumerManager<E> eventConsumer) {
        super(eventConsumer, Collections.emptyList());
    }

    @Override
    protected void addPartitions(QueueKey queueKey, Set<TopicPartitionInfo> partitions, RestoreCallback callback) {
        if (callback != null) {
            for (TopicPartitionInfo partition : partitions) {
                callback.onPartitionRestored(partition);
            }
            callback.onAllPartitionsRestored();
        }
        eventConsumer.addPartitions(partitions);
        for (PartitionedQueueConsumerManager<?> consumer : otherConsumers) {
            consumer.addPartitions(withTopic(partitions, consumer.getTopic()));
        }
    }

}
