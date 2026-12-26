// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.permission;

import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.DashboardInfo;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.HasCustomerId;
import tech.nodeforia.server.common.data.HasTenantId;
import tech.nodeforia.server.common.data.TbResourceInfo;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.id.ApiKeyId;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.DashboardId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TbResourceId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.pat.ApiKeyInfo;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.dao.section.SectionAssignmentService;
import tech.nodeforia.server.service.security.model.SecurityUser;

import java.util.Collection;

@Component
public class CustomerUserPermissions extends AbstractPermissions {

    private final SectionAssignmentService sectionAssignmentService;
    private final UserRolePermissionService userRolePermissionService;

    public CustomerUserPermissions(SectionAssignmentService sectionAssignmentService,
                                   UserRolePermissionService userRolePermissionService) {
        super();
        this.sectionAssignmentService = sectionAssignmentService;
        this.userRolePermissionService = userRolePermissionService;
        put(Resource.ALARM, customerAlarmPermissionChecker);
        put(Resource.ASSET, customerAssetPermissionChecker);
        put(Resource.DEVICE, customerDevicePermissionChecker);
        put(Resource.CUSTOMER, customerPermissionChecker);
        put(Resource.DASHBOARD, customerDashboardPermissionChecker);
        put(Resource.ENTITY_VIEW, customerEntityViewPermissionChecker);
        put(Resource.USER, userPermissionChecker);
        put(Resource.WIDGETS_BUNDLE, widgetsPermissionChecker);
        put(Resource.WIDGET_TYPE, widgetsPermissionChecker);
        put(Resource.EDGE, customerEntityPermissionChecker);
        put(Resource.RPC, rpcPermissionChecker);
        put(Resource.DEVICE_PROFILE, profilePermissionChecker);
        put(Resource.ASSET_PROFILE, profilePermissionChecker);
        put(Resource.TB_RESOURCE, customerResourcePermissionChecker);
        put(Resource.MOBILE_APP_SETTINGS, new PermissionChecker.GenericPermissionChecker(Operation.READ));
        put(Resource.API_KEY, apiKeysPermissionChecker);
    }

    private final PermissionChecker customerAlarmPermissionChecker = new PermissionChecker() {
        @Override
        public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
            if (!canManageAlarms(user, operation)) {
                return false;
            }
            if (!user.getTenantId().equals(entity.getTenantId())) {
                return false;
            }
            if (!(entity instanceof HasCustomerId)) {
                return false;
            }
            return user.getCustomerId().equals(((HasCustomerId) entity).getCustomerId());
        }
    };

    private final PermissionChecker customerEntityPermissionChecker =
            new PermissionChecker.GenericPermissionChecker(Operation.CREATE, Operation.READ, Operation.READ_CREDENTIALS,
                    Operation.READ_ATTRIBUTES, Operation.READ_TELEMETRY, Operation.RPC_CALL, Operation.CLAIM_DEVICES,
                    Operation.WRITE, Operation.WRITE_ATTRIBUTES, Operation.WRITE_TELEMETRY) {

                @Override
                @SuppressWarnings("unchecked")
                public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
                    if (!super.hasPermission(user, operation, entityId, entity)) {
                        return false;
                    }
                    if (!canDoCustomerEntityOperation(user, operation)) {
                        return false;
                    }
                    if (!user.getTenantId().equals(entity.getTenantId())) {
                        return false;
                    }
                    if (!(entity instanceof HasCustomerId)) {
                        return false;
                    }
                    return operation.equals(Operation.CLAIM_DEVICES) || user.getCustomerId().equals(((HasCustomerId) entity).getCustomerId());
                }
            };

    private final PermissionChecker customerPermissionChecker =
            new PermissionChecker.GenericPermissionChecker(Operation.READ, Operation.READ_ATTRIBUTES, Operation.READ_TELEMETRY) {

                @Override
                @SuppressWarnings("unchecked")
                public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
                    if (!super.hasPermission(user, operation, entityId, entity)) {
                        return false;
                    }
                    if (operation != Operation.READ) {
                        return false;
                    }
                    return user.getCustomerId().equals(entityId);
                }

            };

    private final PermissionChecker customerResourcePermissionChecker =
            new PermissionChecker<TbResourceId, TbResourceInfo>() {

                @Override
                @SuppressWarnings("unchecked")
                public boolean hasPermission(SecurityUser user, Operation operation, TbResourceId resourceId, TbResourceInfo resource) {
                    if (operation != Operation.READ) {
                        return false;
                    }
                    if (resource.getResourceType() == null || !resource.getResourceType().isCustomerAccess()) {
                        return false;
                    }
                    if (resource.getTenantId() == null || resource.getTenantId().isNullUid()) {
                        return true;
                    }
                    return user.getTenantId().equals(resource.getTenantId());
                }

            };

    private final PermissionChecker customerAssetPermissionChecker =
            new PermissionChecker.GenericPermissionChecker<EntityId, Asset>(Operation.CREATE, Operation.READ, Operation.READ_CREDENTIALS,
                    Operation.READ_ATTRIBUTES, Operation.READ_TELEMETRY, Operation.RPC_CALL, Operation.CLAIM_DEVICES,
                    Operation.WRITE, Operation.WRITE_ATTRIBUTES, Operation.WRITE_TELEMETRY) {

                @Override
                public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, Asset asset) {
                    if (!super.hasPermission(user, operation, entityId, asset)) {
                        return false;
                    }
                    if (!canDoCustomerEntityOperation(user, operation)) {
                        return false;
                    }
                    return hasSectionScopedEntityPermission(user, operation, asset, asset.getSectionIds());
                }
            };

    private final PermissionChecker customerDevicePermissionChecker =
            new PermissionChecker.GenericPermissionChecker<EntityId, Device>(Operation.CREATE, Operation.READ, Operation.READ_CREDENTIALS,
                    Operation.READ_ATTRIBUTES, Operation.READ_TELEMETRY, Operation.RPC_CALL, Operation.CLAIM_DEVICES,
                    Operation.WRITE, Operation.WRITE_ATTRIBUTES, Operation.WRITE_TELEMETRY) {

                @Override
                public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, Device device) {
                    if (!super.hasPermission(user, operation, entityId, device)) {
                        return false;
                    }
                    if (!canDoCustomerEntityOperation(user, operation)) {
                        return false;
                    }
                    return hasSectionScopedEntityPermission(user, operation, device, device.getSectionIds());
                }
            };

    private final PermissionChecker customerEntityViewPermissionChecker =
            new PermissionChecker.GenericPermissionChecker<EntityId, EntityView>(Operation.CREATE, Operation.READ, Operation.READ_ATTRIBUTES,
                    Operation.READ_TELEMETRY, Operation.WRITE, Operation.WRITE_ATTRIBUTES, Operation.WRITE_TELEMETRY) {

                @Override
                public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, EntityView entityView) {
                    if (!super.hasPermission(user, operation, entityId, entityView)) {
                        return false;
                    }
                    if (!canDoCustomerEntityOperation(user, operation)) {
                        return false;
                    }
                    return hasSectionScopedEntityPermission(user, operation, entityView, entityView.getSectionIds());
                }
            };

    private final PermissionChecker customerDashboardPermissionChecker =
            new PermissionChecker.GenericPermissionChecker<DashboardId, DashboardInfo>(Operation.CREATE, Operation.READ,
                    Operation.READ_ATTRIBUTES, Operation.READ_TELEMETRY, Operation.WRITE) {

                @Override
                public boolean hasPermission(SecurityUser user, Operation operation, DashboardId dashboardId, DashboardInfo dashboard) {
                    if (!super.hasPermission(user, operation, dashboardId, dashboard)) {
                        return false;
                    }
                    boolean manageDashboard = Operation.CREATE.equals(operation) || Operation.WRITE.equals(operation);
                    if (manageDashboard
                            ? !userRolePermissionService.hasCapability(user, UserRoleCapability.MANAGE_DASHBOARDS)
                            : !canReadDashboards(user)) {
                        return false;
                    }
                    if (!user.getTenantId().equals(dashboard.getTenantId())) {
                        return false;
                    }
                    if (!dashboard.isAssignedToCustomer(user.getCustomerId())) {
                        return false;
                    }
                    if (!sectionAssignmentService.hasDirectSections(user.getSectionIds())) {
                        return true;
                    }
                    DashboardSectionAssignment assignment = dashboard.getSectionAssignments() != null
                            ? dashboard.getSectionAssignments().stream()
                            .filter(sectionAssignment -> user.getCustomerId().equals(sectionAssignment.getCustomerId()))
                            .findFirst()
                            .orElse(null)
                            : null;
                    return assignment != null && (manageDashboard
                            ? sectionAssignmentService.hasScopedAssignment(user.getTenantId(), user.getCustomerId(),
                            user.getSectionIds(), assignment.getSectionIds())
                            : sectionAssignmentService.hasScopedAccess(user.getTenantId(), user.getCustomerId(),
                            user.getSectionIds(), assignment.getSectionIds()));
                }

            };

    private final PermissionChecker userPermissionChecker = new PermissionChecker<UserId, User>() {

        @Override
        public boolean hasPermission(SecurityUser user, Operation operation, UserId userId, User userEntity) {
            if (!Authority.CUSTOMER_USER.equals(userEntity.getAuthority())) {
                return false;
            }
            if (!user.getCustomerId().equals(userEntity.getCustomerId())) {
                return false;
            }
            if (!hasSectionScopedEntityPermission(user, operation, userEntity, userEntity.getSectionIds())) {
                return false;
            }
            if (Operation.READ.equals(operation)) {
                return true;
            }
            if (!userRolePermissionService.hasCapability(user, UserRoleCapability.MANAGE_CUSTOMER_USERS)) {
                return false;
            }
            if (userRolePermissionService.resolveUserRole(user) != UserRole.CUSTOMER_ADMIN) {
                return user.getId().equals(userId);
            }
            return true;
        }
    };

    private final PermissionChecker widgetsPermissionChecker = new PermissionChecker.GenericPermissionChecker(Operation.READ) {

        @Override
        @SuppressWarnings("unchecked")
        public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
            if (!super.hasPermission(user, operation, entityId, entity)) {
                return false;
            }
            if (entity.getTenantId() == null || entity.getTenantId().isNullUid()) {
                return true;
            }
            return user.getTenantId().equals(entity.getTenantId());
        }

    };

    private final PermissionChecker rpcPermissionChecker = new PermissionChecker.GenericPermissionChecker(Operation.READ) {

        @Override
        @SuppressWarnings("unchecked")
        public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
            if (!super.hasPermission(user, operation, entityId, entity)) {
                return false;
            }
            if (entity.getTenantId() == null || entity.getTenantId().isNullUid()) {
                return true;
            }
            return user.getTenantId().equals(entity.getTenantId());
        }
    };

    private final PermissionChecker profilePermissionChecker = new PermissionChecker.GenericPermissionChecker(Operation.READ) {

        @Override
        @SuppressWarnings("unchecked")
        public boolean hasPermission(SecurityUser user, Operation operation, EntityId entityId, HasTenantId entity) {
            if (!super.hasPermission(user, operation, entityId, entity)) {
                return false;
            }
            if (entity.getTenantId() == null || entity.getTenantId().isNullUid()) {
                return true;
            }
            return user.getTenantId().equals(entity.getTenantId());
        }
    };

    private final PermissionChecker apiKeysPermissionChecker = new PermissionChecker<ApiKeyId, ApiKeyInfo>() {

        @Override
        public boolean hasPermission(SecurityUser user, Operation operation) {
            return true;
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean hasPermission(SecurityUser user, Operation operation, ApiKeyId entityId, ApiKeyInfo entity) {
            return user.getTenantId().equals(entity.getTenantId());
        }
    };

    private boolean hasSectionScopedEntityPermission(SecurityUser user, Operation operation, HasTenantId entity,
                                                     Collection<tech.nodeforia.server.common.data.id.SectionId> entitySections) {
        if (!user.getTenantId().equals(entity.getTenantId())) {
            return false;
        }
        if (!(entity instanceof HasCustomerId hasCustomerId)) {
            return false;
        }
        CustomerId entityCustomerId = hasCustomerId.getCustomerId();
        if (operation.equals(Operation.CLAIM_DEVICES)) {
            return true;
        }
        if (!user.getCustomerId().equals(entityCustomerId)) {
            return false;
        }
        if (!sectionAssignmentService.hasDirectSections(user.getSectionIds())) {
            return true;
        }
        return switch (operation) {
            case READ, READ_ATTRIBUTES, READ_TELEMETRY, READ_CREDENTIALS ->
                    sectionAssignmentService.hasScopedAccess(user.getTenantId(), user.getCustomerId(), user.getSectionIds(), entitySections);
            default -> sectionAssignmentService.hasScopedAssignment(user.getTenantId(), user.getCustomerId(), user.getSectionIds(), entitySections);
        };
    }

    private boolean canReadDashboards(SecurityUser user) {
        return userRolePermissionService.hasCapability(user, UserRoleCapability.READ_TELEMETRY);
    }

    private boolean canManageAlarms(SecurityUser user, Operation operation) {
        if (operation == Operation.READ || operation == Operation.READ_TELEMETRY || operation == Operation.READ_ATTRIBUTES) {
            return userRolePermissionService.hasCapability(user, UserRoleCapability.READ_TELEMETRY);
        }
        return userRolePermissionService.hasCapability(user, UserRoleCapability.MANAGE_ALARMS);
    }

    private boolean canDoCustomerEntityOperation(SecurityUser user, Operation operation) {
        return switch (operation) {
            case READ, READ_CREDENTIALS, CLAIM_DEVICES -> userRolePermissionService.hasCapability(user, UserRoleCapability.READ_TELEMETRY);
            case READ_ATTRIBUTES -> userRolePermissionService.hasCapability(user, UserRoleCapability.READ_ATTRIBUTES);
            case READ_TELEMETRY -> userRolePermissionService.hasCapability(user, UserRoleCapability.READ_TELEMETRY);
            case RPC_CALL -> userRolePermissionService.hasCapability(user, UserRoleCapability.CALL_RPC);
            case CREATE, WRITE -> userRolePermissionService.hasCapability(user, UserRoleCapability.MANAGE_CUSTOMER_ENTITIES);
            case WRITE_ATTRIBUTES -> userRolePermissionService.hasCapability(user, UserRoleCapability.WRITE_SERVER_ATTRIBUTES)
                    || userRolePermissionService.hasCapability(user, UserRoleCapability.WRITE_SHARED_ATTRIBUTES);
            case WRITE_TELEMETRY -> userRolePermissionService.hasCapability(user, UserRoleCapability.MANAGE_CUSTOMER_ENTITIES);
            default -> false;
        };
    }
}
