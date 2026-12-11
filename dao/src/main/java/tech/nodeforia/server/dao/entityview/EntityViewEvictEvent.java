// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.entityview;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.EntityViewId;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
class EntityViewEvictEvent {

    private final TenantId tenantId;
    private final EntityViewId entityViewId;
    private final EntityId newEntityId;
    private final EntityId oldEntityId;
    private final String newName;
    private final String oldName;
    private EntityView savedEntityView;

}
