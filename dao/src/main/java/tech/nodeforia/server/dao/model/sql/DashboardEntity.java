// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.ShortCustomerInfo;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.DashboardId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.model.BaseVersionedEntity;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.dao.util.mapping.JsonConverter;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = ModelConstants.DASHBOARD_TABLE_NAME)
public final class DashboardEntity extends BaseVersionedEntity<Dashboard> {

    private static final JavaType assignedCustomersType =
            JacksonUtil.constructCollectionType(HashSet.class, ShortCustomerInfo.class);

    @Column(name = ModelConstants.DASHBOARD_TENANT_ID_PROPERTY)
    private UUID tenantId;

    @Column(name = ModelConstants.DASHBOARD_TITLE_PROPERTY)
    private String title;

    @Column(name = ModelConstants.DASHBOARD_IMAGE_PROPERTY)
    private String image;

    @Column(name = ModelConstants.DASHBOARD_ASSIGNED_CUSTOMERS_PROPERTY)
    private String assignedCustomers;

    @Column(name = ModelConstants.DASHBOARD_MOBILE_HIDE_PROPERTY)
    private boolean mobileHide;

    @Column(name = ModelConstants.DASHBOARD_MOBILE_ORDER_PROPERTY)
    private Integer mobileOrder;

    @Convert(converter = JsonConverter.class)
    @Column(name = ModelConstants.DASHBOARD_CONFIGURATION_PROPERTY)
    private JsonNode configuration;

    @Column(name = ModelConstants.EXTERNAL_ID_PROPERTY)
    private UUID externalId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = ModelConstants.DASHBOARD_SECTION_TABLE_NAME, joinColumns = @JoinColumn(name = "dashboard_id"))
    private Set<DashboardSectionAssignmentEmbeddable> sectionAssignments = new LinkedHashSet<>();

    public DashboardEntity() {
        super();
    }

    public DashboardEntity(Dashboard dashboard) {
        super(dashboard);
        if (dashboard.getTenantId() != null) {
            this.tenantId = dashboard.getTenantId().getId();
        }
        this.title = dashboard.getTitle();
        this.image = dashboard.getImage();
        if (dashboard.getAssignedCustomers() != null) {
            try {
                this.assignedCustomers = JacksonUtil.toString(dashboard.getAssignedCustomers());
            } catch (IllegalArgumentException e) {
                log.error("Unable to serialize assigned customers to string!", e);
            }
        }
        this.mobileHide = dashboard.isMobileHide();
        this.mobileOrder = dashboard.getMobileOrder();
        this.configuration = dashboard.getConfiguration();
        if (dashboard.getSectionAssignments() != null) {
            dashboard.getSectionAssignments().forEach(assignment -> {
                if (assignment.getCustomerId() != null && assignment.getSectionIds() != null) {
                    assignment.getSectionIds().forEach(sectionId ->
                            this.sectionAssignments.add(new DashboardSectionAssignmentEmbeddable(assignment.getCustomerId().getId(), sectionId.getId())));
                }
            });
        }
        if (dashboard.getExternalId() != null) {
            this.externalId = dashboard.getExternalId().getId();
        }
    }

    @Override
    public Dashboard toData() {
        Dashboard dashboard = new Dashboard(new DashboardId(this.getUuid()));
        dashboard.setCreatedTime(this.getCreatedTime());
        dashboard.setVersion(version);
        if (tenantId != null) {
            dashboard.setTenantId(TenantId.fromUUID(tenantId));
        }
        dashboard.setTitle(title);
        dashboard.setImage(image);
        if (!StringUtils.isEmpty(assignedCustomers)) {
            try {
                dashboard.setAssignedCustomers(JacksonUtil.fromString(assignedCustomers, assignedCustomersType));
            } catch (IllegalArgumentException e) {
                log.warn("Unable to parse assigned customers!", e);
            }
        }
        dashboard.setMobileHide(mobileHide);
        dashboard.setMobileOrder(mobileOrder);
        dashboard.setConfiguration(configuration);
        dashboard.setSectionAssignments(toSectionAssignments(sectionAssignments));
        if (externalId != null) {
            dashboard.setExternalId(new DashboardId(externalId));
        }
        return dashboard;
    }

    static List<DashboardSectionAssignment> toSectionAssignments(Set<DashboardSectionAssignmentEmbeddable> sectionAssignments) {
        if (sectionAssignments == null || sectionAssignments.isEmpty()) {
            return null;
        }
        Map<UUID, DashboardSectionAssignment> groupedAssignments = new LinkedHashMap<>();
        for (DashboardSectionAssignmentEmbeddable sectionAssignment : sectionAssignments) {
            if (sectionAssignment.getCustomerId() == null || sectionAssignment.getSectionId() == null) {
                continue;
            }
            DashboardSectionAssignment grouped = groupedAssignments.computeIfAbsent(sectionAssignment.getCustomerId(), customerId -> {
                DashboardSectionAssignment assignment = new DashboardSectionAssignment();
                assignment.setCustomerId(new CustomerId(customerId));
                assignment.setSectionIds(new LinkedHashSet<>());
                return assignment;
            });
            grouped.getSectionIds().add(new SectionId(sectionAssignment.getSectionId()));
        }
        return groupedAssignments.values().stream().toList();
    }

}
