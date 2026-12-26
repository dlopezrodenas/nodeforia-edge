// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.section.SectionAssignmentService;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.user.UserDao;
import tech.nodeforia.server.dao.user.UserService;

@Component
public class UserDataValidator extends DataValidator<User> {

    @Autowired
    private UserDao userDao;

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    private CustomerDao customerDao;

    @Autowired
    @Lazy
    private TenantService tenantService;

    @Autowired
    private SectionAssignmentService sectionAssignmentService;

    @Override
    protected void validateCreate(TenantId tenantId, User user) {
        if (!user.getTenantId().getId().equals(ModelConstants.NULL_UUID)) {
            validateNumberOfEntitiesPerTenant(tenantId, EntityType.USER);
        }
    }

    @Override
    protected User validateUpdate(TenantId tenantId, User user) {
        User old = userDao.findById(user.getTenantId(), user.getId().getId());
        if (old == null) {
            throw new DataValidationException("Can't update non existing user!");
        }
        if (!old.getTenantId().equals(user.getTenantId())) {
            throw new DataValidationException("Can't update user tenant id!");
        }
        if (!old.getAuthority().equals(user.getAuthority())) {
            throw new DataValidationException("Can't update user authority!");
        }
        if (!old.getCustomerId().equals(user.getCustomerId())) {
            throw new DataValidationException("Can't update user customer id!");
        }
        return old;
    }

    @Override
    protected void validateDataImpl(TenantId requestTenantId, User user) {
        if (StringUtils.isEmpty(user.getEmail())) {
            throw new DataValidationException("User email should be specified!");
        }

        validateEmail(user.getEmail());

        Authority authority = user.getAuthority();
        if (authority == null) {
            throw new DataValidationException("User authority isn't defined!");
        }
        if (user.getUserRole() == null) {
            user.setUserRole(resolveDefaultRole(authority));
        }
        TenantId tenantId = user.getTenantId();
        if (tenantId == null) {
            tenantId = TenantId.fromUUID(ModelConstants.NULL_UUID);
            user.setTenantId(tenantId);
        }
        CustomerId customerId = user.getCustomerId();
        if (customerId == null) {
            customerId = new CustomerId(ModelConstants.NULL_UUID);
            user.setCustomerId(customerId);
        }

        switch (authority) {
            case SYS_ADMIN:
                if (!tenantId.getId().equals(ModelConstants.NULL_UUID)
                        || !customerId.getId().equals(ModelConstants.NULL_UUID)) {
                    throw new DataValidationException("System administrator can't be assigned neither to tenant nor to customer!");
                }
                if (sectionAssignmentService.hasDirectSections(user.getSectionIds())) {
                    throw new DataValidationException("System administrator can't be assigned to sections!");
                }
                if (user.getUserRole() != UserRole.SYSADMIN) {
                    throw new DataValidationException("System administrator should have SYSADMIN role!");
                }
                break;
            case TENANT_ADMIN:
                if (tenantId.getId().equals(ModelConstants.NULL_UUID)) {
                    throw new DataValidationException("Tenant administrator should be assigned to tenant!");
                } else if (!customerId.getId().equals(ModelConstants.NULL_UUID)) {
                    throw new DataValidationException("Tenant administrator can't be assigned to customer!");
                }
                if (sectionAssignmentService.hasDirectSections(user.getSectionIds())) {
                    throw new DataValidationException("Tenant administrator can't be assigned to sections!");
                }
                if (user.getUserRole() != UserRole.TENANT_ADMIN && user.getUserRole() != UserRole.TENANT_CONFIGURATOR) {
                    throw new DataValidationException("Tenant administrator should have a tenant functional role!");
                }
                break;
            case CUSTOMER_USER:
                if (tenantId.getId().equals(ModelConstants.NULL_UUID)
                        || customerId.getId().equals(ModelConstants.NULL_UUID)) {
                    throw new DataValidationException("Customer user should be assigned to customer!");
                }
                if (user.getUserRole() != UserRole.CUSTOMER_ADMIN
                        && user.getUserRole() != UserRole.CUSTOMER_CONFIGURATOR
                        && user.getUserRole() != UserRole.CUSTOMER_OPERATOR
                        && user.getUserRole() != UserRole.CUSTOMER_VIEWER) {
                    throw new DataValidationException("Customer user should have a customer functional role!");
                }
                sectionAssignmentService.validateCustomerSections(user.getTenantId(), user.getCustomerId(), user.getSectionIds(), "User");
                break;
            default:
                break;
        }

        if (!tenantId.getId().equals(ModelConstants.NULL_UUID)) {
            if (!tenantService.tenantExists(user.getTenantId())) {
                throw new DataValidationException("User is referencing to non-existent tenant!");
            }
        }
        if (!customerId.getId().equals(ModelConstants.NULL_UUID)) {
            Customer customer = customerDao.findById(tenantId, user.getCustomerId().getId());
            if (customer == null) {
                throw new DataValidationException("User is referencing to non-existent customer!");
            } else if (!customer.getTenantId().getId().equals(tenantId.getId())) {
                throw new DataValidationException("User can't be assigned to customer from different tenant!");
            }
        }
    }

    private UserRole resolveDefaultRole(Authority authority) {
        return switch (authority) {
            case SYS_ADMIN -> UserRole.SYSADMIN;
            case TENANT_ADMIN -> UserRole.TENANT_ADMIN;
            default -> UserRole.CUSTOMER_ADMIN;
        };
    }
}
