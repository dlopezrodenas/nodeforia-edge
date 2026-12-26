// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.ShortCustomerInfo;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.section.SectionAssignmentService;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DashboardDataValidator extends DataValidator<Dashboard> {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private SectionAssignmentService sectionAssignmentService;

    @Override
    protected void validateCreate(TenantId tenantId, Dashboard data) {
        validateMaxDashboardsPerTenant(tenantId);
    }

    public void validateMaxDashboardsPerTenant(TenantId tenantId) {
        validateNumberOfEntitiesPerTenant(tenantId, EntityType.DASHBOARD);
    }

    @Override
    protected void validateDataImpl(TenantId tenantId, Dashboard dashboard) {
        validateString("Dashboard title", dashboard.getTitle());
        if (dashboard.getTenantId() == null) {
            throw new DataValidationException("Dashboard should be assigned to tenant!");
        } else {
            if (!tenantService.tenantExists(dashboard.getTenantId())) {
                throw new DataValidationException("Dashboard is referencing to non-existent tenant!");
            }
        }
        validateSectionAssignments(dashboard);
    }

    private void validateSectionAssignments(Dashboard dashboard) {
        if (dashboard.getSectionAssignments() == null || dashboard.getSectionAssignments().isEmpty()) {
            return;
        }
        Set<CustomerId> assignedCustomerIds = dashboard.getAssignedCustomers() != null
                ? dashboard.getAssignedCustomers().stream().map(ShortCustomerInfo::getCustomerId).collect(Collectors.toSet())
                : Set.of();
        Set<CustomerId> validatedCustomers = new HashSet<>();
        for (DashboardSectionAssignment assignment : dashboard.getSectionAssignments()) {
            if (assignment == null || assignment.getCustomerId() == null || assignment.getCustomerId().isNullUid()) {
                throw new DataValidationException("Dashboard section assignments require a valid customer!");
            }
            if (!validatedCustomers.add(assignment.getCustomerId())) {
                throw new DataValidationException("Dashboard section assignments must be grouped by customer!");
            }
            if (!assignedCustomerIds.contains(assignment.getCustomerId())) {
                throw new DataValidationException("Dashboard sections can only be assigned for customers that already have access to the dashboard!");
            }
            sectionAssignmentService.validateCustomerSections(dashboard.getTenantId(), assignment.getCustomerId(), assignment.getSectionIds(), "Dashboard");
        }
    }
}
