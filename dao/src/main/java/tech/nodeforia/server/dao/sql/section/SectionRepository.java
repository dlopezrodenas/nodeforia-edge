// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.section;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tech.nodeforia.server.dao.model.sql.SectionEntity;

import java.util.List;
import java.util.UUID;

public interface SectionRepository extends JpaRepository<SectionEntity, UUID> {

    @Query("SELECT s FROM SectionEntity s WHERE s.tenantId = :tenantId AND s.customerId = :customerId " +
            "AND (s.deleted IS NULL OR s.deleted = false) " +
            "AND (:searchText is NULL OR ilike(s.searchText, concat('%', :searchText, '%')) = true)")
    Page<SectionEntity> findByTenantIdAndCustomerId(@Param("tenantId") UUID tenantId,
                                                     @Param("customerId") UUID customerId,
                                                     @Param("searchText") String searchText,
                                                     Pageable pageable);

    @Query("SELECT s FROM SectionEntity s WHERE s.tenantId = :tenantId AND s.customerId = :customerId " +
            "AND (s.deleted IS NULL OR s.deleted = false) ORDER BY s.searchText ASC")
    List<SectionEntity> findTreeByTenantIdAndCustomerId(@Param("tenantId") UUID tenantId, @Param("customerId") UUID customerId);

    @Query("SELECT s FROM SectionEntity s WHERE s.tenantId = :tenantId AND s.customerId = :customerId " +
            "ORDER BY s.searchText ASC")
    List<SectionEntity> findTreeByTenantIdAndCustomerIdIncludingDeleted(@Param("tenantId") UUID tenantId,
                                                                        @Param("customerId") UUID customerId);

    @Query("SELECT s FROM SectionEntity s WHERE s.tenantId = :tenantId AND s.customerId = :customerId AND s.name = :name AND " +
            "(s.deleted IS NULL OR s.deleted = false) AND " +
            "((:parentSectionId IS NULL AND s.parentSectionId IS NULL) OR s.parentSectionId = :parentSectionId)")
    SectionEntity findByTenantIdAndCustomerIdAndNameAndParent(@Param("tenantId") UUID tenantId,
                                                               @Param("customerId") UUID customerId,
                                                               @Param("name") String name,
                                                               @Param("parentSectionId") UUID parentSectionId);
}
