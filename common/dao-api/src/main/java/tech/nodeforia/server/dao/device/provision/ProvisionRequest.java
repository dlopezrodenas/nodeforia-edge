// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.device.provision;

import lombok.AllArgsConstructor;
import lombok.Data;
import tech.nodeforia.server.common.data.device.credentials.ProvisionDeviceCredentialsData;
import tech.nodeforia.server.common.data.device.profile.ProvisionDeviceProfileCredentials;
import tech.nodeforia.server.common.data.security.DeviceCredentialsType;

@Data
@AllArgsConstructor
public class ProvisionRequest {
    private String deviceName;
    private DeviceCredentialsType credentialsType;
    private ProvisionDeviceCredentialsData credentialsData;
    private ProvisionDeviceProfileCredentials credentials;
    private Boolean gateway;
}
