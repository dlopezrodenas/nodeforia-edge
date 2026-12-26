// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.edge.EdgeDao;
import tech.nodeforia.server.dao.section.SectionDao;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;

import static tech.nodeforia.server.dao.model.ModelConstants.NULL_UUID;

@Component
@AllArgsConstructor
public class EdgeDataValidator extends DataValidator<Edge> {

    private final EdgeDao edgeDao;
    private final TenantService tenantService;
    private final CustomerDao customerDao;
    private final SectionDao sectionDao;

    @Override
    protected void validateCreate(TenantId tenantId, Edge edge) {
        validateNumberOfEntitiesPerTenant(tenantId, EntityType.EDGE);
    }

    @Override
    protected Edge validateUpdate(TenantId tenantId, Edge edge) {
        Edge old = edgeDao.findById(edge.getTenantId(), edge.getId().getId());
        if (old == null) {
            throw new DataValidationException("Can't update non existing edge!");
        }
        if (!old.getTenantId().equals(edge.getTenantId())) {
            throw new DataValidationException("Can't update edge tenant id!");
        }
        return old;
    }

    @Override
    protected void validateDataImpl(TenantId tenantId, Edge edge) {
        validateString("Edge name", edge.getName());
        validateString("Edge type", edge.getType());
        if (StringUtils.isEmpty(edge.getSecret())) {
            throw new DataValidationException("Edge secret should be specified!");
        }
        if (StringUtils.isEmpty(edge.getRoutingKey())) {
            throw new DataValidationException("Edge routing key should be specified!");
        }
        if (edge.getTenantId() == null) {
            throw new DataValidationException("Edge should be assigned to tenant!");
        } else {
            if (!tenantService.tenantExists(edge.getTenantId())) {
                throw new DataValidationException("Edge is referencing to non-existent tenant!");
            }
        }
        if (edge.getCustomerId() == null) {
            edge.setCustomerId(new CustomerId(NULL_UUID));
        } else if (!edge.getCustomerId().getId().equals(NULL_UUID)) {
            Customer customer = customerDao.findById(edge.getTenantId(), edge.getCustomerId().getId());
            if (customer == null) {
                throw new DataValidationException("Can't assign edge to non-existent customer!");
            }
            if (!customer.getTenantId().getId().equals(edge.getTenantId().getId())) {
                throw new DataValidationException("Can't assign edge to customer from different tenant!");
            }
        }

        if (edge.getSectionId() != null) {
            if (edge.getCustomerId() == null || edge.getCustomerId().getId().equals(NULL_UUID)) {
                throw new DataValidationException("Edge section can be assigned only when edge is assigned to customer!");
            }
            Section section = sectionDao.findById(edge.getTenantId(), edge.getSectionId().getId());
            if (section == null) {
                throw new DataValidationException("Can't assign edge to non-existent section!");
            }
            if (!section.getCustomerId().equals(edge.getCustomerId())) {
                throw new DataValidationException("Edge section should belong to the same customer as edge!");
            }
        }
    }

}
