// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.edge;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;

import java.io.Serial;
import java.io.Serializable;

@Getter
@EqualsAndHashCode
@RequiredArgsConstructor
@Builder
public class RelatedEdgesCacheKey implements Serializable {

    @Serial
    private static final long serialVersionUID = 5118170671697650121L;

    private final TenantId tenantId;
    private final EntityId entityId;

    @Override
    public String toString() {
        return "{" + tenantId + "}" + entityId;
    }

}
