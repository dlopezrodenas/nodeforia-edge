// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.JobId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.job.task.TaskResult;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.gen.transport.TransportProtos.JobStatsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskResultProto;
import tech.nodeforia.server.queue.TbQueueCallback;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

@Lazy
@Service
@Slf4j
public class JobStatsService {

    private final TbQueueProducer<TbProtoQueueMsg<JobStatsMsg>> producer;

    public JobStatsService(TaskProcessorQueueFactory queueFactory) {
        this.producer = queueFactory.createJobStatsProducer();
    }

    public void reportTaskResult(TenantId tenantId, JobId jobId, TaskResult result) {
        report(tenantId, jobId, JobStatsMsg.newBuilder()
                .setTaskResult(TaskResultProto.newBuilder()
                        .setValue(JacksonUtil.toString(result))
                        .build()));
    }

    public void reportAllTasksSubmitted(TenantId tenantId, JobId jobId, int tasksCount) {
        report(tenantId, jobId, JobStatsMsg.newBuilder()
                .setTotalTasksCount(tasksCount));
    }

    private void report(TenantId tenantId, JobId jobId, JobStatsMsg.Builder statsMsg) {
        log.debug("[{}][{}] Reporting: {}", tenantId, jobId, statsMsg);
        statsMsg.setTenantIdMSB(tenantId.getId().getMostSignificantBits())
                .setTenantIdLSB(tenantId.getId().getLeastSignificantBits())
                .setJobIdMSB(jobId.getId().getMostSignificantBits())
                .setJobIdLSB(jobId.getId().getLeastSignificantBits());

        // using job id as msg key so that all stats for a certain job are submitted to the same partition
        TbProtoQueueMsg<JobStatsMsg> msg = new TbProtoQueueMsg<>(jobId.getId(), statsMsg.build());
        producer.send(TopicPartitionInfo.builder().topic(producer.getDefaultTopic()).build(), msg, TbQueueCallback.EMPTY);
    }

}
