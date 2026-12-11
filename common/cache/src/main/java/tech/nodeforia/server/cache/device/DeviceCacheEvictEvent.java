// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.device;

import lombok.Data;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
public class DeviceCacheEvictEvent {

    private final TenantId tenantId;
    private final DeviceId deviceId;
    private final String newName;
    private final String oldName;
    private Device savedDevice;

}
