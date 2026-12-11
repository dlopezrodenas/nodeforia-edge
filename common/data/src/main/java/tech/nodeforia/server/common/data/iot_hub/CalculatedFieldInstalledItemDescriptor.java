// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.iot_hub;

import lombok.Data;
import tech.nodeforia.server.common.data.id.CalculatedFieldId;
import tech.nodeforia.server.common.data.id.EntityId;

@Data
public class CalculatedFieldInstalledItemDescriptor implements IotHubInstalledItemDescriptor {

    private CalculatedFieldId calculatedFieldId;
    private EntityId entityId;

}
