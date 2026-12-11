// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.job;

import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.JobId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.job.Job;
import tech.nodeforia.server.common.data.job.JobFilter;
import tech.nodeforia.server.common.data.job.JobStats;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.entity.EntityDaoService;

public interface JobService extends EntityDaoService {

    Job saveJob(TenantId tenantId, Job job);

    Job findJobById(TenantId tenantId, JobId jobId);

    void cancelJob(TenantId tenantId, JobId jobId);

    void markAsFailed(TenantId tenantId, JobId jobId, String error);

    void processStats(TenantId tenantId, JobId jobId, JobStats jobStats);

    PageData<Job> findJobsByFilter(TenantId tenantId, JobFilter filter, PageLink pageLink);

    Job findLatestJobByKey(TenantId tenantId, String key);

    void deleteJob(TenantId tenantId, JobId jobId);

    int deleteJobsByEntityId(TenantId tenantId, EntityId entityId);

}
