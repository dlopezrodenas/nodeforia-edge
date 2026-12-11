// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.system;

import tech.nodeforia.server.common.data.FeaturesInfo;
import tech.nodeforia.server.common.data.SystemInfo;

public interface SystemInfoService {

    SystemInfo getSystemInfo();

    FeaturesInfo getFeaturesInfo();

}
