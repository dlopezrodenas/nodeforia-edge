// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.section;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.DaoUtil;
import tech.nodeforia.server.dao.model.sql.SectionEntity;
import tech.nodeforia.server.dao.section.SectionDao;
import tech.nodeforia.server.dao.sql.JpaAbstractDao;
import tech.nodeforia.server.dao.util.SqlDao;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@SqlDao
public class JpaSectionDao extends JpaAbstractDao<SectionEntity, Section> implements SectionDao {

    private final SectionRepository sectionRepository;

    @Override
    protected Class<SectionEntity> getEntityClass() {
        return SectionEntity.class;
    }

    @Override
    protected JpaRepository<SectionEntity, UUID> getRepository() {
        return sectionRepository;
    }

    @Override
    @Transactional
    public Section save(TenantId tenantId, Section section) {
        if (tenantId == null || !tenantId.equals(section.getTenantId())) {
            throw new DataValidationException("Invalid section tenant!");
        }
        // A replicated UUID may already be owned by a different tenant or customer.
        if (section.getId() != null) {
            sectionRepository.findById(section.getId().getId()).ifPresent(existing -> {
                if (!tenantId.getId().equals(existing.getTenantId())
                        || !section.getCustomerId().getId().equals(existing.getCustomerId())) {
                    throw new DataValidationException("Can't change section ownership!");
                }
            });
        }
        return super.save(tenantId, section);
    }

    @Override
    public Section findById(TenantId tenantId, UUID key) {
        Section section = findByIdIncludingDeleted(tenantId, key);
        if (section != null && Boolean.TRUE.equals(section.getDeleted())) {
            return null;
        }
        return section;
    }

    @Override
    public Section findByIdIncludingDeleted(TenantId tenantId, UUID id) {
        return sectionRepository.findById(id)
                .filter(entity -> tenantId.getId().equals(entity.getTenantId()))
                .map(SectionEntity::toData).orElse(null);
    }

    @Override
    public PageData<Section> findByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId, PageLink pageLink) {
        return DaoUtil.toPageData(sectionRepository.findByTenantIdAndCustomerId(
                tenantId.getId(), customerId.getId(), pageLink.getTextSearch(), DaoUtil.toPageable(pageLink)));
    }

    @Override
    public List<Section> findTreeByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId) {
        return DaoUtil.convertDataList(sectionRepository.findTreeByTenantIdAndCustomerId(tenantId.getId(), customerId.getId()));
    }

    @Override
    public List<Section> findTreeByTenantIdAndCustomerIdIncludingDeleted(TenantId tenantId, CustomerId customerId) {
        return DaoUtil.convertDataList(sectionRepository.findTreeByTenantIdAndCustomerIdIncludingDeleted(
                tenantId.getId(), customerId.getId()));
    }

    @Override
    public Section findByTenantIdAndCustomerIdAndNameAndParent(TenantId tenantId, CustomerId customerId, String name, SectionId parentSectionId) {
        return DaoUtil.getData(sectionRepository.findByTenantIdAndCustomerIdAndNameAndParent(
                tenantId.getId(), customerId.getId(), name, parentSectionId != null ? parentSectionId.getId() : null));
    }
}
