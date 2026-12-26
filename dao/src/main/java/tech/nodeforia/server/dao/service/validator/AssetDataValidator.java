// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.asset.AssetDao;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.section.SectionAssignmentService;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;

import static tech.nodeforia.server.dao.model.ModelConstants.NULL_UUID;

@Component
public class AssetDataValidator extends DataValidator<Asset> {

    @Autowired
    private AssetDao assetDao;

    @Autowired
    @Lazy
    private TenantService tenantService;

    @Autowired
    private CustomerDao customerDao;

    @Autowired
    private SectionAssignmentService sectionAssignmentService;

    @Override
    protected void validateCreate(TenantId tenantId, Asset asset) {
        validateNumberOfEntitiesPerTenant(tenantId, EntityType.ASSET);
    }

    @Override
    protected Asset validateUpdate(TenantId tenantId, Asset asset) {
        Asset old = assetDao.findById(asset.getTenantId(), asset.getId().getId());
        if (old == null) {
            throw new DataValidationException("Can't update non existing asset!");
        }
        return old;
    }

    @Override
    protected void validateDataImpl(TenantId tenantId, Asset asset) {
        validateString("Asset name", asset.getName());
        if (asset.getTenantId() == null) {
            throw new DataValidationException("Asset should be assigned to tenant!");
        } else {
            if (!tenantService.tenantExists(asset.getTenantId())) {
                throw new DataValidationException("Asset is referencing to non-existent tenant!");
            }
        }
        if (asset.getCustomerId() == null) {
            asset.setCustomerId(new CustomerId(NULL_UUID));
        } else if (!asset.getCustomerId().getId().equals(NULL_UUID)) {
            Customer customer = customerDao.findById(tenantId, asset.getCustomerId().getId());
            if (customer == null) {
                throw new DataValidationException("Can't assign asset to non-existent customer!");
            }
            if (!customer.getTenantId().equals(asset.getTenantId())) {
                throw new DataValidationException("Can't assign asset to customer from different tenant!");
            }
        }
        sectionAssignmentService.validateCustomerSections(asset.getTenantId(), asset.getCustomerId(), asset.getSectionIds(), "Asset");
    }
}
