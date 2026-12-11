// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.DeviceProfileId;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
@Builder
public class DeviceInfoFilter {

    private TenantId tenantId;
    private CustomerId customerId;
    private EdgeId edgeId;
    private String type;
    private DeviceProfileId deviceProfileId;
    private Boolean active;

}
