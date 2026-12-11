// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.api;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.id.JobId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.job.Job;
import tech.nodeforia.server.common.msg.queue.TbCallback;

public interface JobManager {

    ListenableFuture<Job> submitJob(Job job); // TODO: rate limits

    ListenableFuture<Job> submitJob(Job job, TbCallback finishCallback);

    void cancelJob(TenantId tenantId, JobId jobId);

    void reprocessJob(TenantId tenantId, JobId jobId);

    void onJobUpdate(Job job);

}
