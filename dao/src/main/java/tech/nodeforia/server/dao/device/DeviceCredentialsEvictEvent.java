// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.device;

import lombok.Data;

@Data
public class DeviceCredentialsEvictEvent {

    private final String newCredentialsId;
    private final String oldCredentialsId;

}
