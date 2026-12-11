// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.eventsourcing;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
@Builder
public class ActionEntityEvent<T> {
    private final TenantId tenantId;
    private final T entity;
    private final EntityId entityId;
    private final EdgeId edgeId;
    private final String body;
    private final ActionType actionType;
}
