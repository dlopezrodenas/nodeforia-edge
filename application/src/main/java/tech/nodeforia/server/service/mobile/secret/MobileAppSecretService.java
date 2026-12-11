// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.mobile.secret;

import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.security.model.JwtPair;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface MobileAppSecretService {

    String generateMobileAppSecret(SecurityUser securityUser);

    JwtPair getJwtPair(String secret) throws ThingsboardException;

}
