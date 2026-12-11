// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.vc.data;

import lombok.Getter;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.sync.ie.EntityExportData;

import java.util.List;

@Getter
public class EntitiesContentGitRequest extends PendingGitRequest<List<EntityExportData>> {

    private final String versionId;
    private final EntityType entityType;

    public EntitiesContentGitRequest(TenantId tenantId, String versionId, EntityType entityType) {
        super(tenantId);
        this.versionId = versionId;
        this.entityType = entityType;
    }
}
