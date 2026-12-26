// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class SectionAssignmentServiceTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000201"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000201"));
    private static final CustomerId OTHER_CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000202"));
    private static final SectionId ROOT_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000201"));
    private static final SectionId CHILD_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000202"));
    private static final SectionId GRANDCHILD_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000203"));
    private static final SectionId SIBLING_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000204"));

    @Mock
    private SectionService sectionService;

    @InjectMocks
    private SectionAssignmentService service;

    @Test
    void resolveSectionScopeIds_includesDescendants() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        Set<UUID> scopeIds = service.resolveSectionScopeIds(TENANT_ID, CUSTOMER_ID, Set.of(ROOT_ID));

        assertThat(scopeIds).containsExactlyInAnyOrder(
                ROOT_ID.getId(),
                CHILD_ID.getId(),
                GRANDCHILD_ID.getId(),
                SIBLING_ID.getId()
        );
    }

    @Test
    void resolveSectionScopeIds_unionsMultipleDirectSections() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        Set<UUID> scopeIds = service.resolveSectionScopeIds(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID, SIBLING_ID));

        assertThat(scopeIds).containsExactlyInAnyOrder(
                CHILD_ID.getId(),
                GRANDCHILD_ID.getId(),
                SIBLING_ID.getId()
        );
    }

    @Test
    void hasScopedAccess_allowsOnlySameBranch() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(GRANDCHILD_ID))).isTrue();
        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(ROOT_ID))).isFalse();
        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(SIBLING_ID))).isFalse();
    }

    @Test
    void hasScopedAccess_usesUnionOfMultipleDirectSections() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID, SIBLING_ID), Set.of(CHILD_ID))).isTrue();
        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID, SIBLING_ID), Set.of(SIBLING_ID))).isTrue();
        assertThat(service.hasScopedAccess(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID, SIBLING_ID), Set.of(ROOT_ID))).isFalse();
    }

    @Test
    void hasScopedAssignment_requiresEveryRequestedSectionToBeInScope() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        assertThat(service.hasScopedAssignment(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(CHILD_ID, GRANDCHILD_ID))).isTrue();
        assertThat(service.hasScopedAssignment(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(CHILD_ID, SIBLING_ID))).isFalse();
    }

    @Test
    void validateCustomerSections_rejectsParentChildOverlap() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        assertThatThrownBy(() -> service.validateCustomerSections(TENANT_ID, CUSTOMER_ID, Set.of(ROOT_ID, CHILD_ID), "Asset"))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("parent section and its child section");
    }

    @Test
    void validateCustomerSections_allowsSiblingSections() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        service.validateCustomerSections(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID, SIBLING_ID), "Device");
    }

    @Test
    void validateCustomerSections_rejectsDifferentCustomerSection() {
        Section foreignSection = section(CHILD_ID, OTHER_CUSTOMER_ID, null);
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(List.of(foreignSection));

        assertThatThrownBy(() -> service.validateCustomerSections(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), "User"))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("different customer");
    }

    @Test
    void rejectsAncestorOverlapBeyond256Levels() {
        var tree = new java.util.ArrayList<Section>();
        Section last = section(ROOT_ID, CUSTOMER_ID, null);
        tree.add(last);
        for (int i = 0; i < 257; i++) {
            last = section(new SectionId(UUID.randomUUID()), CUSTOMER_ID, last.getId());
            tree.add(last);
        }
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(tree);
        var ids = Set.of(ROOT_ID, last.getId());
        assertThatThrownBy(() -> service.validateCustomerSections(TENANT_ID, CUSTOMER_ID, ids, "Asset"))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("parent section");
    }

    @Test
    void validateCustomerSections_requiresCustomerWhenSectionsProvided() {
        assertThatThrownBy(() -> service.validateCustomerSections(TENANT_ID, null, Set.of(CHILD_ID), "Dashboard"))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("require a customer assignment");
    }

    @Test
    void validateRelationSections_allowsSameAndDescendantOnly() {
        given(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(sectionTree());

        service.validateRelationSections(TENANT_ID, CUSTOMER_ID, Set.of(ROOT_ID), Set.of(GRANDCHILD_ID));
        service.validateRelationSections(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(CHILD_ID));
        assertThatThrownBy(() -> service.validateRelationSections(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(ROOT_ID)))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Relation between these sections is not allowed");
        assertThatThrownBy(() -> service.validateRelationSections(TENANT_ID, CUSTOMER_ID, Set.of(CHILD_ID), Set.of(SIBLING_ID)))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Relation between these sections is not allowed");
    }

    private List<Section> sectionTree() {
        return List.of(
                section(ROOT_ID, CUSTOMER_ID, null),
                section(CHILD_ID, CUSTOMER_ID, ROOT_ID),
                section(GRANDCHILD_ID, CUSTOMER_ID, CHILD_ID),
                section(SIBLING_ID, CUSTOMER_ID, ROOT_ID)
        );
    }

    private static Section section(SectionId id, CustomerId customerId, SectionId parentId) {
        Section section = new Section(id);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(customerId);
        section.setParentSectionId(parentId);
        section.setName("section-" + id.getId());
        return section;
    }
}
