// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.task;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.gen.transport.TransportProtos.JobStatsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskProto;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.memory.InMemoryStorage;
import tech.nodeforia.server.queue.memory.InMemoryTbQueueConsumer;
import tech.nodeforia.server.queue.memory.InMemoryTbQueueProducer;
import tech.nodeforia.server.queue.settings.TasksQueueConfig;

@Component
@ConditionalOnExpression("'${queue.type:null}'=='in-memory'")
@RequiredArgsConstructor
public class InMemoryTaskProcessorQueueFactory implements TaskProcessorQueueFactory {

    private final InMemoryStorage storage;
    private final TasksQueueConfig tasksQueueConfig;

    @Override
    public TbQueueConsumer<TbProtoQueueMsg<TaskProto>> createTaskConsumer(JobType jobType) {
        return new InMemoryTbQueueConsumer<>(storage, jobType.getTasksTopic());
    }

    @Override
    public TbQueueProducer<TbProtoQueueMsg<JobStatsMsg>> createJobStatsProducer() {
        return new InMemoryTbQueueProducer<>(storage, tasksQueueConfig.getStatsTopic());
    }

}
