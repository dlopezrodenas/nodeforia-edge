// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth;

import tech.nodeforia.server.service.security.model.SecurityUser;

public class MfaConfigurationToken extends AbstractJwtAuthenticationToken {
    public MfaConfigurationToken(SecurityUser securityUser) {
        super(securityUser);
    }
}
