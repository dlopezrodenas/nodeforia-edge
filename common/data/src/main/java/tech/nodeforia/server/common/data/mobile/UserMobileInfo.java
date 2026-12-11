// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.mobile;

import com.fasterxml.jackson.databind.JsonNode;
import tech.nodeforia.server.common.data.HomeDashboardInfo;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.mobile.app.MobileAppVersionInfo;
import tech.nodeforia.server.common.data.mobile.app.StoreInfo;


public record UserMobileInfo(User user,
                             StoreInfo storeInfo,
                             MobileAppVersionInfo versionInfo,
                             HomeDashboardInfo homeDashboardInfo,
                             JsonNode pages) {
}
