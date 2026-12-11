// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.sync.vc;

import lombok.Data;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.id.EntityId;

@Data
@NoArgsConstructor
public class VersionedEntityInfo {
    private EntityId externalId;

    public VersionedEntityInfo(EntityId externalId) {
        this.externalId = externalId;
    }
}
