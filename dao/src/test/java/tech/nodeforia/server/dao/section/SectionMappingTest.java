// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import org.junit.jupiter.api.Test;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.dao.model.sql.SectionEntity;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SectionMappingTest {

    private final SectionId id = new SectionId(UUID.randomUUID());
    private final CustomerId customer = new CustomerId(UUID.randomUUID());

    @Test
    void preservesHierarchyAndRevisionAcrossJsonAndPersistence() {
        Section section = new Section(id);
        section.setTenantId(TenantId.fromUUID(UUID.randomUUID()));
        section.setCustomerId(customer);
        section.setParentSectionId(new SectionId(UUID.randomUUID()));
        section.setCreatedTime(1720000000000L);
        section.setName("Planta");
        section.setVersion(9L);
        section.setAdditionalInfo(JacksonUtil.toJsonNode("{\"floor\":2}"));
        Section restored = new SectionEntity(new Section(section)).toData();
        String json = JacksonUtil.toString(restored);
        assertThat(JacksonUtil.toJsonNode(json).path("id").path("id").asText()).isEqualTo(id.getId().toString());
        assertThat(JacksonUtil.fromString(json, Section.class)).isEqualTo(section);
    }

    @Test
    void legacyViewWithExplicitNullCanBeCopied() {
        EntityView view = JacksonUtil.fromString("{\"sectionIds\":null}", EntityView.class);
        assertThat(new EntityView(view).getSectionIds()).isEmpty();
    }

    @Test
    void assignmentsCannotChangeThroughCallerCollectionOrEntityCopies() {
        var ids = new LinkedHashSet<>(Set.of(id));
        var view = new EntityView();
        var asset = new Asset();
        var device = new Device();
        var user = new User();
        view.setSectionIds(ids);
        asset.setSectionIds(ids);
        device.setSectionIds(ids);
        user.setSectionIds(ids);
        user.setUserRole(UserRole.CUSTOMER_VIEWER);
        ids.clear();
        assertThat(new EntityView(view).getSectionIds()).containsExactly(id);
        assertThat(new Asset(asset).getSectionIds()).containsExactly(id);
        assertThat(new Device(device).getSectionIds()).containsExactly(id);
        User copy = new User(user);
        user.getSectionIds().clear();
        assertThat(copy.getSectionIds()).containsExactly(id);
        assertThat(copy.getUserRole()).isEqualTo(UserRole.CUSTOMER_VIEWER);
    }

    @Test
    void dashboardAndEdgeCopiesRetainScope() {
        var assignment = new DashboardSectionAssignment();
        assignment.setCustomerId(customer);
        assignment.getSectionIds().add(id);
        Dashboard dashboard = new Dashboard();
        dashboard.setSectionAssignments(List.of(assignment));
        Dashboard copy = new Dashboard(dashboard);
        assignment.getSectionIds().clear();
        assertThat(copy.getSectionAssignments().get(0).getSectionIds()).containsExactly(id);
        assertThat(copy.getSectionAssignments().get(0).getCustomerId()).isEqualTo(customer);
        Edge edge = new Edge();
        edge.setSectionId(id);
        assertThat(new Edge(edge).getSectionId()).isEqualTo(id);
    }
}
