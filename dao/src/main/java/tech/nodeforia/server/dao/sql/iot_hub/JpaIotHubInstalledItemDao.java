// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.iot_hub;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.id.IotHubInstalledItemId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.iot_hub.IotHubInstalledItem;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.page.SortOrder;
import tech.nodeforia.server.dao.DaoUtil;
import tech.nodeforia.server.dao.iot_hub.IotHubInstalledItemDao;
import tech.nodeforia.server.dao.model.sql.IotHubInstalledItemEntity;
import tech.nodeforia.server.dao.sql.JpaAbstractDao;
import tech.nodeforia.server.dao.util.SqlDao;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@SqlDao
@Component
@RequiredArgsConstructor
class JpaIotHubInstalledItemDao extends JpaAbstractDao<IotHubInstalledItemEntity, IotHubInstalledItem> implements IotHubInstalledItemDao {

    private final IotHubInstalledItemRepository repository;

    @Override
    public Optional<IotHubInstalledItem> findByTenantIdAndId(TenantId tenantId, IotHubInstalledItemId installedItemId) {
        return repository.findByTenantIdAndId(tenantId.getId(), installedItemId.getId()).map(DaoUtil::getData);
    }

    @Override
    public PageData<IotHubInstalledItem> findByTenantId(TenantId tenantId, List<String> itemTypes, UUID itemId, PageLink pageLink) {
        return DaoUtil.toPageData(repository.findByTenantId(
                tenantId.getId(),
                itemTypes == null || itemTypes.isEmpty() ? null : itemTypes,
                itemId,
                StringUtils.defaultIfEmpty(pageLink.getTextSearch(), null),
                toPageRequest(pageLink))
        );
    }

    @Override
    public List<UUID> findInstalledItemIdsByTenantId(TenantId tenantId) {
        return repository.findInstalledItemIdsByTenantId(tenantId.getId());
    }

    @Override
    public List<UUID> findInstalledItemIdsByTenantIdAndItemIdIn(TenantId tenantId, Collection<UUID> itemIds) {
        return repository.findInstalledItemIdsByTenantIdAndItemIdIn(tenantId.getId(), itemIds);
    }

    @Override
    public long countByTenantId(TenantId tenantId, String itemType) {
        return repository.countByTenantId(tenantId.getId(), itemType);
    }

    @Override
    public Map<UUID, Long> findInstalledItemCounts(TenantId tenantId, String itemType) {
        List<Object[]> results = repository.findInstalledItemCounts(tenantId.getId(), itemType);
        Map<UUID, Long> counts = new HashMap<>();
        for (Object[] row : results) {
            counts.put((UUID) row[0], (Long) row[1]);
        }
        return counts;
    }

    @Override
    public void deleteByTenantId(TenantId tenantId) {
        repository.deleteByTenantId(tenantId.getId());
    }

    @Override
    public boolean deleteByTenantIdAndId(TenantId tenantId, IotHubInstalledItemId installedItemId) {
        return repository.deleteByTenantIdAndIdIn(tenantId.getId(), Set.of(installedItemId.getId())) > 0;
    }

    private static PageRequest toPageRequest(PageLink pageLink) {
        Sort sort;
        SortOrder sortOrder = pageLink.getSortOrder();
        if (sortOrder == null) {
            sort = Sort.by(Sort.Direction.DESC, "createdTime");
        } else {
            sort = Sort.by(
                    Sort.Direction.fromString(sortOrder.getDirection().name()),
                    sortOrder.getProperty()
            ).and(Sort.by(Sort.Direction.ASC, "id"));
        }
        return PageRequest.of(pageLink.getPage(), pageLink.getPageSize(), sort);
    }

    @Override
    protected Class<IotHubInstalledItemEntity> getEntityClass() {
        return IotHubInstalledItemEntity.class;
    }

    @Override
    protected JpaRepository<IotHubInstalledItemEntity, UUID> getRepository() {
        return repository;
    }

}
