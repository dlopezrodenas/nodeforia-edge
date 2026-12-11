// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.eventsourcing;

import lombok.Data;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.relation.EntityRelation;

@Data
public class RelationActionEvent {
    private final TenantId tenantId;
    private final EntityRelation relation;
    private final ActionType actionType;
}
