// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.permission;

import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.service.security.model.SecurityUser;

import java.util.EnumSet;
import java.util.Map;

@Service
public class UserRolePermissionService {

    private static final EnumSet<UserRoleCapability> SYSADMIN_CAPABILITIES = EnumSet.allOf(UserRoleCapability.class);
    private static final EnumSet<UserRoleCapability> TENANT_ADMIN_CAPABILITIES = EnumSet.of(
            UserRoleCapability.MANAGE_TENANT_USERS,
            UserRoleCapability.MANAGE_CUSTOMER_USERS,
            UserRoleCapability.MANAGE_CUSTOMERS,
            UserRoleCapability.MANAGE_SECTIONS,
            UserRoleCapability.MANAGE_TENANT_ENTITIES,
            UserRoleCapability.MANAGE_CUSTOMER_ENTITIES,
            UserRoleCapability.MANAGE_ENTITY_TYPES,
            UserRoleCapability.MANAGE_DASHBOARDS,
            UserRoleCapability.MANAGE_ALARMS,
            UserRoleCapability.MANAGE_NOTIFICATIONS,
            UserRoleCapability.MANAGE_CALCULATED_FIELDS,
            UserRoleCapability.MANAGE_SCHEDULERS,
            UserRoleCapability.READ_TELEMETRY,
            UserRoleCapability.READ_ATTRIBUTES,
            UserRoleCapability.WRITE_SERVER_ATTRIBUTES,
            UserRoleCapability.WRITE_SHARED_ATTRIBUTES,
            UserRoleCapability.CALL_RPC,
            UserRoleCapability.MANAGE_EDGES,
            UserRoleCapability.MANAGE_RULE_CHAINS,
            UserRoleCapability.USE_SYSTEM_RULE_CHAINS,
            UserRoleCapability.EXPORT_RULE_CHAINS,
            UserRoleCapability.CREATE_REPORTS,
            UserRoleCapability.READ_REPORTS,
            UserRoleCapability.MANAGE_REPORTS,
            UserRoleCapability.GENERATE_REPORTS,
            UserRoleCapability.PREVIEW_REPORTS,
            UserRoleCapability.ASSIGN_REPORTS,
            UserRoleCapability.DOWNLOAD_REPORTS,
            UserRoleCapability.DELEGATE_REPORT_EXECUTION
    );
    private static final EnumSet<UserRoleCapability> TENANT_CONFIGURATOR_CAPABILITIES = EnumSet.of(
            UserRoleCapability.MANAGE_TENANT_ENTITIES,
            UserRoleCapability.MANAGE_ENTITY_TYPES,
            UserRoleCapability.MANAGE_RULE_CHAINS,
            UserRoleCapability.USE_SYSTEM_RULE_CHAINS,
            UserRoleCapability.EXPORT_RULE_CHAINS,
            UserRoleCapability.MANAGE_EDGES,
            UserRoleCapability.MANAGE_SCHEDULERS,
            UserRoleCapability.READ_TELEMETRY,
            UserRoleCapability.READ_ATTRIBUTES,
            UserRoleCapability.WRITE_SERVER_ATTRIBUTES,
            UserRoleCapability.WRITE_SHARED_ATTRIBUTES,
            UserRoleCapability.CALL_RPC,
            UserRoleCapability.CREATE_REPORTS,
            UserRoleCapability.READ_REPORTS,
            UserRoleCapability.MANAGE_REPORTS,
            UserRoleCapability.GENERATE_REPORTS,
            UserRoleCapability.PREVIEW_REPORTS,
            UserRoleCapability.ASSIGN_REPORTS,
            UserRoleCapability.DOWNLOAD_REPORTS
    );
    private static final EnumSet<UserRoleCapability> CUSTOMER_ADMIN_CAPABILITIES = EnumSet.of(
            UserRoleCapability.MANAGE_CUSTOMER_USERS,
            UserRoleCapability.MANAGE_SECTIONS,
            UserRoleCapability.MANAGE_CUSTOMER_ENTITIES,
            UserRoleCapability.MANAGE_DASHBOARDS,
            UserRoleCapability.MANAGE_ALARMS,
            UserRoleCapability.MANAGE_NOTIFICATIONS,
            UserRoleCapability.MANAGE_CALCULATED_FIELDS,
            UserRoleCapability.MANAGE_SCHEDULERS,
            UserRoleCapability.READ_TELEMETRY,
            UserRoleCapability.READ_ATTRIBUTES,
            UserRoleCapability.WRITE_SERVER_ATTRIBUTES,
            UserRoleCapability.WRITE_SHARED_ATTRIBUTES,
            UserRoleCapability.CALL_RPC,
            UserRoleCapability.CREATE_REPORTS,
            UserRoleCapability.READ_REPORTS,
            UserRoleCapability.MANAGE_REPORTS,
            UserRoleCapability.GENERATE_REPORTS,
            UserRoleCapability.PREVIEW_REPORTS,
            UserRoleCapability.ASSIGN_REPORTS,
            UserRoleCapability.DOWNLOAD_REPORTS
    );
    private static final EnumSet<UserRoleCapability> CUSTOMER_CONFIGURATOR_CAPABILITIES = EnumSet.of(
            UserRoleCapability.MANAGE_SCHEDULERS,
            UserRoleCapability.READ_TELEMETRY,
            UserRoleCapability.READ_ATTRIBUTES,
            UserRoleCapability.WRITE_SERVER_ATTRIBUTES,
            UserRoleCapability.WRITE_SHARED_ATTRIBUTES,
            UserRoleCapability.CALL_RPC,
            UserRoleCapability.CREATE_REPORTS,
            UserRoleCapability.READ_REPORTS,
            UserRoleCapability.MANAGE_REPORTS,
            UserRoleCapability.GENERATE_REPORTS,
            UserRoleCapability.PREVIEW_REPORTS,
            UserRoleCapability.ASSIGN_REPORTS,
            UserRoleCapability.DOWNLOAD_REPORTS
    );
    private static final EnumSet<UserRoleCapability> CUSTOMER_OPERATOR_CAPABILITIES = EnumSet.of(
            UserRoleCapability.READ_TELEMETRY,
            UserRoleCapability.CALL_RPC
    );
    private static final EnumSet<UserRoleCapability> CUSTOMER_VIEWER_CAPABILITIES = EnumSet.of(
            UserRoleCapability.READ_TELEMETRY
    );

    static {
        CUSTOMER_ADMIN_CAPABILITIES.add(UserRoleCapability.READ_RECEIVED_REPORTS);
        CUSTOMER_CONFIGURATOR_CAPABILITIES.add(UserRoleCapability.READ_RECEIVED_REPORTS);
        CUSTOMER_OPERATOR_CAPABILITIES.add(UserRoleCapability.READ_RECEIVED_REPORTS);
        CUSTOMER_VIEWER_CAPABILITIES.add(UserRoleCapability.READ_RECEIVED_REPORTS);
    }

    private static final Map<UserRole, EnumSet<UserRoleCapability>> ROLE_CAPABILITIES = Map.of(
            UserRole.SYSADMIN, SYSADMIN_CAPABILITIES,
            UserRole.TENANT_ADMIN, TENANT_ADMIN_CAPABILITIES,
            UserRole.TENANT_CONFIGURATOR, TENANT_CONFIGURATOR_CAPABILITIES,
            UserRole.CUSTOMER_ADMIN, CUSTOMER_ADMIN_CAPABILITIES,
            UserRole.CUSTOMER_CONFIGURATOR, CUSTOMER_CONFIGURATOR_CAPABILITIES,
            UserRole.CUSTOMER_OPERATOR, CUSTOMER_OPERATOR_CAPABILITIES,
            UserRole.CUSTOMER_VIEWER, CUSTOMER_VIEWER_CAPABILITIES
    );

    public boolean hasCapability(SecurityUser user, UserRoleCapability capability) {
        if (user == null) {
            return false;
        }
        UserRole role = resolveUserRole(user);
        EnumSet<UserRoleCapability> capabilities = ROLE_CAPABILITIES.get(role);
        return capabilities != null && capabilities.contains(capability);
    }

    public UserRole resolveUserRole(SecurityUser user) {
        if (user.getUserRole() != null) {
            return user.getUserRole();
        }
        if (Authority.SYS_ADMIN.equals(user.getAuthority())) {
            return UserRole.SYSADMIN;
        }
        if (Authority.TENANT_ADMIN.equals(user.getAuthority())) {
            return UserRole.TENANT_ADMIN;
        }
        return UserRole.CUSTOMER_ADMIN;
    }

    public boolean isTenantConfigurator(SecurityUser user) {
        return resolveUserRole(user) == UserRole.TENANT_CONFIGURATOR;
    }

    public boolean isCustomerReadOnly(SecurityUser user) {
        UserRole role = resolveUserRole(user);
        return role == UserRole.CUSTOMER_OPERATOR || role == UserRole.CUSTOMER_VIEWER;
    }
}
