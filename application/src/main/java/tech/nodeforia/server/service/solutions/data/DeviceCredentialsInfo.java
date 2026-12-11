// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data;

import lombok.Data;
import tech.nodeforia.server.common.data.security.DeviceCredentials;

@Data
public class DeviceCredentialsInfo {

    String name;
    String type;
    DeviceCredentials credentials;
    String customerName;
    boolean gateway;

}
