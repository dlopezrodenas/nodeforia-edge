// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.oauth2;

import tech.nodeforia.server.common.data.oauth2.OAuth2ClientLoginInfo;
import tech.nodeforia.server.common.data.oauth2.OAuth2Client;

public class OAuth2Utils {
    public static final String OAUTH2_AUTHORIZATION_PATH_TEMPLATE = "/oauth2/authorization/%s";

    public static OAuth2ClientLoginInfo toClientLoginInfo(OAuth2Client registration) {
        OAuth2ClientLoginInfo client = new OAuth2ClientLoginInfo();
        client.setName(registration.getLoginButtonLabel());
        client.setUrl(String.format(OAUTH2_AUTHORIZATION_PATH_TEMPLATE, registration.getUuidId().toString()));
        client.setIcon(registration.getLoginButtonIcon());
        return client;
    }

}
