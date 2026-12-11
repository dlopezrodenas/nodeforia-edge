// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.task;

import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskProto;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

public interface TaskProducerQueueFactory {

    TbQueueProducer<TbProtoQueueMsg<TaskProto>> createTaskProducer(JobType jobType);

}
