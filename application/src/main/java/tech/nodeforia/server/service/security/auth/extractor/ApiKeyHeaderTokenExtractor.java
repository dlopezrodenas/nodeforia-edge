// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth.extractor;

import org.springframework.stereotype.Component;

import static tech.nodeforia.server.config.ThingsboardSecurityConfiguration.API_KEY_HEADER_PREFIX;

@Component(value = "apiKeyHeaderTokenExtractor")
public class ApiKeyHeaderTokenExtractor extends AbstractHeaderTokenExtractor {

    public ApiKeyHeaderTokenExtractor() {
        super(API_KEY_HEADER_PREFIX);
    }

}
