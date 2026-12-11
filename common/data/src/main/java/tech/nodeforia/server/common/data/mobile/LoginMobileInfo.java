// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.mobile;

import tech.nodeforia.server.common.data.mobile.app.MobileAppVersionInfo;
import tech.nodeforia.server.common.data.mobile.app.StoreInfo;
import tech.nodeforia.server.common.data.oauth2.OAuth2ClientLoginInfo;

import java.util.List;

public record LoginMobileInfo(List<OAuth2ClientLoginInfo> oAuth2ClientLoginInfos,
                              StoreInfo storeInfo,
                              MobileAppVersionInfo versionInfo) {
}
