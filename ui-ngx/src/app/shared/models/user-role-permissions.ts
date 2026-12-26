// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Authority } from './authority.enum';
import type { AuthUser } from './user.model';
import { UserRoleCapability } from './user-role-capability.enum';
import { UserRole } from './user-role.enum';

const capabilities = (...values: UserRoleCapability[]): ReadonlySet<UserRoleCapability> => new Set(values);

const allCapabilities = capabilities(...Object.values(UserRoleCapability));

export const USER_ROLE_CAPABILITIES: Readonly<Record<UserRole, ReadonlySet<UserRoleCapability>>> = Object.freeze({
  [UserRole.SYSADMIN]: allCapabilities,
  [UserRole.TENANT_ADMIN]: allCapabilities,
  [UserRole.TENANT_CONFIGURATOR]: capabilities(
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
    UserRoleCapability.DOWNLOAD_REPORTS,
    UserRoleCapability.ASSIGN_REPORTS
  ),
  [UserRole.CUSTOMER_ADMIN]: capabilities(
    UserRoleCapability.READ_RECEIVED_REPORTS,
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
    UserRoleCapability.DOWNLOAD_REPORTS,
    UserRoleCapability.ASSIGN_REPORTS
  ),
  [UserRole.CUSTOMER_CONFIGURATOR]: capabilities(
    UserRoleCapability.READ_RECEIVED_REPORTS,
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
    UserRoleCapability.DOWNLOAD_REPORTS,
    UserRoleCapability.ASSIGN_REPORTS
  ),
  [UserRole.CUSTOMER_OPERATOR]: capabilities(
    UserRoleCapability.READ_RECEIVED_REPORTS,
    UserRoleCapability.READ_TELEMETRY,
    UserRoleCapability.CALL_RPC
  ),
  [UserRole.CUSTOMER_VIEWER]: capabilities(
    UserRoleCapability.READ_RECEIVED_REPORTS,
    UserRoleCapability.READ_TELEMETRY
  )
});

export const resolveUserRole = (authUser?: AuthUser | null): UserRole | undefined => {
  if (!authUser) {
    return undefined;
  }
  if (authUser.userRole) {
    return authUser.userRole;
  }
  switch (authUser.authority) {
    case Authority.SYS_ADMIN:
      return UserRole.SYSADMIN;
    case Authority.TENANT_ADMIN:
      return UserRole.TENANT_ADMIN;
    default:
      return UserRole.CUSTOMER_ADMIN;
  }
};

export const hasUserRoleCapability = (authUser: AuthUser | null | undefined,
                                      capability: UserRoleCapability): boolean => {
  const role = resolveUserRole(authUser);
  return !!role && USER_ROLE_CAPABILITIES[role]?.has(capability) === true;
};

export const hasAnyUserRoleCapability = (authUser: AuthUser | null | undefined,
                                         requiredCapabilities: readonly UserRoleCapability[]): boolean =>
  requiredCapabilities.some(capability => hasUserRoleCapability(authUser, capability));

export const hasAllUserRoleCapabilities = (authUser: AuthUser | null | undefined,
                                           requiredCapabilities: readonly UserRoleCapability[]): boolean =>
  requiredCapabilities.every(capability => hasUserRoleCapability(authUser, capability));
