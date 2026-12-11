// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.Set;

@Data
@Builder
public class TbResourceInfoFilter {

    private TenantId tenantId;
    private Set<ResourceType> resourceTypes;
    private Set<ResourceSubType> resourceSubTypes;

}
