// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth.extractor;

import org.springframework.stereotype.Component;

import static tech.nodeforia.server.config.ThingsboardSecurityConfiguration.BEARER_HEADER_PREFIX;

@Component(value = "jwtHeaderTokenExtractor")
public class JwtHeaderTokenExtractor extends AbstractHeaderTokenExtractor {

    public JwtHeaderTokenExtractor() {
        super(BEARER_HEADER_PREFIX);
    }

}
