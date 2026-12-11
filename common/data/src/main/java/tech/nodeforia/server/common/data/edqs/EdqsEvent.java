// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.edqs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.ObjectType;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
@AllArgsConstructor
@Builder
public class EdqsEvent {
    
    private final TenantId tenantId;
    private final ObjectType objectType;
    private final EdqsEventType eventType;
    private final EdqsObject object;

}
