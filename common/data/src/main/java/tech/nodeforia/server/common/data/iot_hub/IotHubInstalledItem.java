// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.iot_hub;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.BaseData;
import tech.nodeforia.server.common.data.HasTenantId;
import tech.nodeforia.server.common.data.id.IotHubInstalledItemId;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
public class IotHubInstalledItem extends BaseData<IotHubInstalledItemId> implements HasTenantId {

    private TenantId tenantId;
    private UUID itemId;
    private UUID itemVersionId;
    private String itemName;
    private String itemType;
    private String version;
    private IotHubInstalledItemDescriptor descriptor;

    public IotHubInstalledItem() {
        super();
    }

    public IotHubInstalledItem(IotHubInstalledItemId id) {
        super(id);
    }

}
