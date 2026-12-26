// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.security;

public enum UserRole {

    SYSADMIN,
    TENANT_ADMIN,
    TENANT_CONFIGURATOR,
    CUSTOMER_ADMIN,
    CUSTOMER_CONFIGURATOR,
    CUSTOMER_OPERATOR,
    CUSTOMER_VIEWER;

    public static UserRole parse(String value) {
        if (value != null && !value.isEmpty()) {
            for (UserRole current : UserRole.values()) {
                if (current.name().equalsIgnoreCase(value)) {
                    return current;
                }
            }
        }
        return null;
    }
}
