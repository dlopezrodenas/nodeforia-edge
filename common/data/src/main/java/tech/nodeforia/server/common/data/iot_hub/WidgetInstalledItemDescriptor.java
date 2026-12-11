// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.iot_hub;

import lombok.Data;
import tech.nodeforia.server.common.data.id.WidgetTypeId;

@Data
public class WidgetInstalledItemDescriptor implements IotHubInstalledItemDescriptor {

    private WidgetTypeId widgetTypeId;

}
