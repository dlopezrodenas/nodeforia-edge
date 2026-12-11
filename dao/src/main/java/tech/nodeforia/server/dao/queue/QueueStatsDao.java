// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.queue;

import tech.nodeforia.server.common.data.id.QueueStatsId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.queue.QueueStats;
import tech.nodeforia.server.dao.Dao;
import tech.nodeforia.server.dao.TenantEntityDao;

import java.util.List;

public interface QueueStatsDao extends Dao<QueueStats>, TenantEntityDao<QueueStats> {

    QueueStats findByTenantIdQueueNameAndServiceId(TenantId tenantId, String queueName, String serviceId);

    void deleteByTenantId(TenantId tenantId);

    List<QueueStats> findByIds(TenantId tenantId, List<QueueStatsId> queueStatsIds);

}