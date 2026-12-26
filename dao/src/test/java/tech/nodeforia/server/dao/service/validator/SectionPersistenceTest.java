// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.relation.EntityRelation;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.dao.asset.AssetService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.relation.RelationService;
import tech.nodeforia.server.dao.section.SectionDao;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.dao.service.AbstractServiceTest;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DaoSqlTest
public class SectionPersistenceTest extends AbstractServiceTest {
    @Autowired private CustomerService customers;
    @Autowired private SectionService sections;
    @Autowired private SectionDao dao;
    @Autowired private AssetService assets;
    @Autowired private RelationService relations;
    @Autowired private DeviceDataValidator devices;
    @Autowired private EntityViewDataValidator views;
    @Autowired private UserDataValidator users;
    @Autowired private DashboardDataValidator dashboards;
    @Autowired private EdgeDataValidator edges;

    @Test
    public void equalRevisionsConvergeByTimeThenMutationIdRegardlessOfReplayOrder() {
        Customer owner = customer("Concurrent");
        Section first = sections.saveSection(tenantId, section(owner, "First"));
        Section second = new Section(first);
        second.setName("Second");
        second.setModifiedTime(first.getModifiedTime() + 1);
        second.setMutationId(new java.util.UUID(0, 1));
        Section winner = new Section(second);
        winner.setName("Final");
        winner.setMutationId(new java.util.UUID(0, 2));
        sections.applySectionSync(tenantId, second, false);
        assertThat(sections.findSectionById(tenantId, first.getId()).getName()).isEqualTo("Second");
        for (Section incoming : java.util.List.of(winner, first, second, winner)) {
            sections.applySectionSync(tenantId, incoming, false);
            Section saved = sections.findSectionById(tenantId, first.getId());
            assertThat(saved.getName()).isEqualTo("Final");
            assertThat(saved.getVersion()).isEqualTo(first.getVersion());
            assertThat(saved.getMutationId()).isEqualTo(winner.getMutationId());
        }
    }

    @Test
    public void fullSyncPreservesOfflineCreationUntilAcknowledged() {
        Customer owner = customer("Offline");
        Section local = sections.saveSection(tenantId, section(owner, "Local"));
        sections.reconcileCustomerSections(tenantId, owner.getId(), java.util.Set.of());
        assertThat(sections.findSectionById(tenantId, local.getId())).isNotNull();
        sections.applySectionSync(tenantId, new Section(local), false);
        sections.reconcileCustomerSections(tenantId, owner.getId(), java.util.Set.of());
        assertThat(sections.findSectionById(tenantId, local.getId())).isNull();
    }

    @Test
    public void syncNeverTransfersOwnershipOrRevivesDeletedRows() {
        Customer owner = customer("A");
        Section original = sections.saveSection(tenantId, section(owner, "Original"));
        Section incoming = new Section(original);
        incoming.setCustomerId(customer("B").getId());
        incoming.setVersion(3L);
        incoming.setName("Foreign");
        assertThatThrownBy(() -> sections.applySectionSync(tenantId, incoming, false))
                .isInstanceOf(DataValidationException.class);
        incoming.setCustomerId(owner.getId());
        incoming.setName("Offline");
        sections.applySectionSync(tenantId, incoming, false);
        sections.applySectionSync(tenantId, original, true);
        sections.applySectionSync(tenantId, incoming, false);
        assertThat(sections.findSectionById(tenantId, original.getId())).isNull();
    }

    @Test
    public void createsTreeAndProtectsParentsUntilLastLeafIsDeleted() {
        Customer owner = customer("A");
        Section root = sections.saveSection(tenantId, section(owner, "Root"));
        Section child = section(owner, "Child");
        child.setParentSectionId(root.getId());
        Section saved = sections.saveSection(tenantId, child);
        assertThat(sections.findTreeByTenantIdAndCustomerId(tenantId, owner.getId()))
                .extracting(Section::getId).containsExactlyInAnyOrder(root.getId(), saved.getId());
        assertThatThrownBy(() -> sections.saveSection(tenantId, section(owner, "Root")))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("already exists");
        assertThatThrownBy(() -> sections.deleteSectionById(tenantId, root.getId()))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("child sections");
        sections.deleteSectionById(tenantId, saved.getId());
        sections.deleteSectionById(tenantId, root.getId());
        assertThat(sections.findTreeByTenantIdAndCustomerId(tenantId, owner.getId())).isEmpty();
    }

    @Test
    public void cannotReadOrDeleteAnotherTenantsSectionByUuid() {
        Section saved = dao.save(tenantId, section(customer("Owner"), "Private"));
        TenantId other = TenantId.fromUUID(UUID.randomUUID());
        assertThat(sections.findSectionById(other, saved.getId())).isNull();
        assertThat(sections.findSectionByIdIncludingDeleted(other, saved.getId())).isNull();
        sections.deleteSectionById(other, saved.getId());
        assertThat(sections.findSectionById(tenantId, saved.getId())).isNotNull();
    }

    @Test
    public void cannotOverwriteAnotherTenantsSectionThroughDao() {
        Section saved = dao.save(tenantId, section(customer("Owner"), "Private"));
        TenantId other = TenantId.fromUUID(UUID.randomUUID());
        saved.setTenantId(other);
        assertThatThrownBy(() -> dao.save(other, saved)).isInstanceOf(DataValidationException.class);
        assertThat(sections.findSectionById(tenantId, saved.getId())).isNotNull();
    }

    @Test
    public void rejectsSplitDashboardAssignmentsThatBypassAncestorValidation() {
        Customer owner = customer("A");
        Section root = dao.save(tenantId, section(owner, "Root"));
        Section child = section(owner, "Child");
        child.setParentSectionId(root.getId());
        Section saved = dao.save(tenantId, child);
        Dashboard dashboard = new Dashboard();
        dashboard.setTenantId(tenantId);
        dashboard.setTitle("Dashboard");
        dashboard.addAssignedCustomer(owner);
        dashboard.setSectionAssignments(List.of(root, saved).stream().map(s -> {
            var assignment = new DashboardSectionAssignment();
            assignment.setCustomerId(owner.getId());
            assignment.setSectionIds(Set.of(s.getId()));
            return assignment;
        }).toList());
        assertThatThrownBy(() -> dashboards.validateDataImpl(tenantId, dashboard))
                .isInstanceOf(DataValidationException.class);
    }

    @Test
    public void rejectsCustomerFromDifferentTenantAndCustomerChanges() {
        Customer owner = customer("Owner");
        Section existing = dao.save(tenantId, section(owner, "Root"));
        existing.setCustomerId(customer("Other").getId());
        assertThatThrownBy(() -> sections.saveSection(tenantId, existing))
                .isInstanceOf(DataValidationException.class);
        TenantId other = TenantId.fromUUID(UUID.randomUUID());
        Section invalid = section(owner, "Foreign");
        invalid.setTenantId(other);
        assertThatThrownBy(() -> sections.saveSection(other, invalid))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("customer");
    }

    @Test
    public void rejectsSectionsWithoutCustomer() {
        Set<SectionId> ids = Set.of(new SectionId(UUID.randomUUID()));
        Device device = new Device();
        device.setTenantId(tenantId);
        device.setName("Device");
        device.setSectionIds(ids);
        assertThatThrownBy(() -> devices.validateDataImpl(tenantId, device))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("sections");
    }

    @Test
    public void rejectsEntityViewSectionsWithoutCustomer() {
        EntityView view = new EntityView();
        view.setTenantId(tenantId);
        view.setName("View");
        view.setType("Test");
        view.setSectionIds(Set.of(new SectionId(UUID.randomUUID())));
        assertThatThrownBy(() -> views.validateDataImpl(tenantId, view))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("sections");
    }

    @Test
    public void directAndBatchWritesCannotBypassSectionDirection() {
        Customer owner = customer("A");
        Section parent = dao.save(tenantId, section(owner, "Root"));
        Section leaf = section(owner, "Leaf");
        leaf.setParentSectionId(parent.getId());
        Section child = dao.save(tenantId, leaf);
        Asset from = scopedAsset(owner, child);
        Asset to = scopedAsset(owner, parent);
        var invalid = new EntityRelation(from.getId(), to.getId(), EntityRelation.CONTAINS_TYPE);
        var valid = new EntityRelation(to.getId(), from.getId(), EntityRelation.CONTAINS_TYPE);
        assertThatThrownBy(() -> relations.saveRelation(tenantId, invalid)).isInstanceOf(DataValidationException.class);
        assertThatThrownBy(() -> relations.saveRelations(tenantId, List.of(valid, invalid))).isInstanceOf(DataValidationException.class);
        assertThatThrownBy(() -> relations.saveRelationAsync(tenantId, invalid).get())
                .hasCauseInstanceOf(DataValidationException.class);
        assertThat(relations.saveRelation(tenantId, valid)).isNotNull();
    }

    private Asset scopedAsset(Customer owner, Section section) {
        Asset asset = new Asset();
        asset.setTenantId(tenantId);
        asset.setType("Test");
        asset.setName(section.getName());
        asset.setCustomerId(owner.getId());
        asset.setSectionIds(Set.of(section.getId()));
        return assets.saveAsset(asset);
    }

    @Test
    public void validatesOwnershipAndClearsAssignmentsOnCustomerChange() {
        Customer owner = customer("A");
        Customer other = customer("B");
        Section root = dao.save(tenantId, section(owner, "Root"));
        Asset asset = new Asset();
        asset.setTenantId(tenantId);
        asset.setType("Test");
        asset.setName("Pump");
        asset.setCustomerId(owner.getId());
        asset.setSectionIds(Set.of(root.getId()));
        Asset saved = assets.saveAsset(asset);
        assertThat(saved.getSectionIds()).containsExactly(root.getId());
        assets.assignAssetToCustomer(tenantId, saved.getId(), other.getId());
        assertThat(assets.findAssetById(tenantId, saved.getId()).getSectionIds()).isEmpty();

        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail("viewer@example.org");
        user.setAuthority(Authority.CUSTOMER_USER);
        user.setCustomerId(other.getId());
        user.setSectionIds(Set.of(root.getId()));
        assertThatThrownBy(() -> users.validateDataImpl(tenantId, user))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("different customer");

        Edge edge = new Edge();
        edge.setTenantId(tenantId);
        edge.setName("E");
        edge.setType("Test");
        edge.setRoutingKey("E");
        edge.setSecret("test");
        edge.setCustomerId(other.getId());
        edge.setSectionId(root.getId());
        assertThatThrownBy(() -> edges.validateDataImpl(tenantId, edge))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("same customer");

        Dashboard dashboard = new Dashboard();
        dashboard.setTitle("Dashboard");
        dashboard.setTenantId(tenantId);
        DashboardSectionAssignment assignment = new DashboardSectionAssignment();
        assignment.setCustomerId(owner.getId());
        assignment.setSectionIds(Set.of(root.getId()));
        dashboard.setSectionAssignments(List.of(assignment));
        assertThatThrownBy(() -> dashboards.validateDataImpl(tenantId, dashboard))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("already have access");
        dashboard.addAssignedCustomer(owner);
        dashboards.validateDataImpl(tenantId, dashboard);
        dashboard.removeAssignedCustomer(owner);
        assertThat(dashboard.getSectionAssignments()).isNullOrEmpty();
    }

    private Customer customer(String title) {
        Customer customer = new Customer();
        customer.setTenantId(tenantId);
        customer.setTitle(title);
        return customers.saveCustomer(customer);
    }

    private Section section(Customer owner, String name) {
        Section section = new Section();
        section.setTenantId(tenantId);
        section.setCustomerId(owner.getId());
        section.setName(name);
        return section;
    }
}
