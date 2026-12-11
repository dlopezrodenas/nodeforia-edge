// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.vc.data;

import lombok.Getter;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.sync.ie.EntityExportData;

@Getter
public class EntityContentGitRequest extends PendingGitRequest<EntityExportData> {

    private final String versionId;
    private final EntityId entityId;

    public EntityContentGitRequest(TenantId tenantId, String versionId, EntityId entityId) {
        super(tenantId);
        this.versionId = versionId;
        this.entityId = entityId;
    }
}
