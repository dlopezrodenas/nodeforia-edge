// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.section.SectionDao;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;

@Component
@RequiredArgsConstructor
public class SectionDataValidator extends DataValidator<Section> {

    private final SectionDao sectionDao;
    private final CustomerDao customerDao;

    @Override
    protected void validateDataImpl(TenantId tenantId, Section section) {
        if (tenantId == null || !tenantId.equals(section.getTenantId())) {
            throw new DataValidationException("Section must belong to the current tenant!");
        }
        if (section.getCustomerId() == null || section.getCustomerId().isNullUid()) {
            throw new DataValidationException("Customer id should be specified!");
        }
        validateString("Section name", section.getName());
        if (section.getParentSectionId() != null && section.getId() != null && section.getId().equals(section.getParentSectionId())) {
            throw new DataValidationException("Section can't be parent of itself!");
        }

        Section conflict = sectionDao.findByTenantIdAndCustomerIdAndNameAndParent(
                section.getTenantId(), section.getCustomerId(), section.getName(), section.getParentSectionId());
        if (conflict != null && (section.getId() == null || !section.getId().equals(conflict.getId()))) {
            throw new DataValidationException("Section with such name already exists at this hierarchy level!");
        }
    }

    @Override
    protected void validateCreate(TenantId tenantId, Section section) {
        var customer = customerDao.findById(tenantId, section.getCustomerId().getId());
        if (customer == null || !tenantId.equals(customer.getTenantId())) {
            throw new DataValidationException("Section requires a customer of the current tenant!");
        }
    }

    @Override
    protected Section validateUpdate(TenantId tenantId, Section section) {
        Section old = sectionDao.findById(tenantId, section.getId().getId());
        if (old == null) {
            throw new DataValidationException("Can't update non-existing section!");
        }
        if (!old.getCustomerId().equals(section.getCustomerId())) {
            throw new DataValidationException("Can't change section customer!");
        }
        return old;
    }
}
