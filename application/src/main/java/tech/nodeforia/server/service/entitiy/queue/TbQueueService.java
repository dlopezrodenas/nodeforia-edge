// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.queue;

import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.id.QueueId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.queue.Queue;

import java.util.List;

public interface TbQueueService {

    Queue saveQueue(Queue queue);

    Queue saveQueue(Queue queue, boolean create);

    void deleteQueue(TenantId tenantId, QueueId queueId);

    void deleteQueueByQueueName(TenantId tenantId, String queueName);

    void updateQueuesByTenants(List<TenantId> tenantIds, TenantProfile newTenantProfile, TenantProfile oldTenantProfile);
}
