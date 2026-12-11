// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.customer.CustomerServiceImpl;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;

@Component
public class CustomerDataValidator extends DataValidator<Customer> {

    @Autowired
    private CustomerDao customerDao;

    @Autowired
    private TenantService tenantService;

    @Override
    protected void validateCreate(TenantId tenantId, Customer customer) {
        validateNumberOfEntitiesPerTenant(tenantId, EntityType.CUSTOMER);
    }

    @Override
    protected Customer validateUpdate(TenantId tenantId, Customer customer) {
        Customer old = customerDao.findById(customer.getTenantId(), customer.getId().getId());
        if (old == null) {
            throw new DataValidationException("Can't update non existing customer!");
        }
        return old;
    }

    @Override
    protected void validateDataImpl(TenantId tenantId, Customer customer) {
        validateString("Customer title", customer.getTitle());
        if (customer.getTitle().equals(CustomerServiceImpl.PUBLIC_CUSTOMER_TITLE)) {
            throw new DataValidationException("'Public' title for customer is system reserved!");
        }
        if (!StringUtils.isEmpty(customer.getEmail())) {
            validateEmail(customer.getEmail());
        }
        if (customer.getTenantId() == null) {
            throw new DataValidationException("Customer should be assigned to tenant!");
        } else {
            if (!tenantService.tenantExists(customer.getTenantId())) {
                throw new DataValidationException("Customer is referencing to non-existent tenant!");
            }
        }
    }
}
