// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.job;

import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.JobId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.job.Job;
import tech.nodeforia.server.common.data.job.JobFilter;
import tech.nodeforia.server.common.data.job.JobStatus;
import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.Dao;

public interface JobDao extends Dao<Job> {

    PageData<Job> findByTenantIdAndFilter(TenantId tenantId, JobFilter filter, PageLink pageLink);

    Job findByIdForUpdate(TenantId tenantId, JobId jobId);

    Job findLatestByTenantIdAndKey(TenantId tenantId, String key);

    boolean existsByTenantAndKeyAndStatusOneOf(TenantId tenantId, String key, JobStatus... statuses);

    boolean existsByTenantIdAndTypeAndStatusOneOf(TenantId tenantId, JobType type, JobStatus... statuses);

    boolean existsByTenantIdAndEntityIdAndStatusOneOf(TenantId tenantId, EntityId entityId, JobStatus... statuses);

    Job findOldestByTenantIdAndTypeAndStatusForUpdate(TenantId tenantId, JobType type, JobStatus status);

    void removeByTenantId(TenantId tenantId);

    int removeByEntityId(TenantId tenantId, EntityId entityId);

}
