// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.permission;

import org.springframework.stereotype.Component;

@Component
public class MfaConfigurationPermissions extends AbstractPermissions {

    public MfaConfigurationPermissions() {
        super();
        // for compatibility with PE
    }

}
