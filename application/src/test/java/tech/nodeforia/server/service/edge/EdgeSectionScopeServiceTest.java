/**
 * Copyright © 2026-2026 Diego López Ródenas
 *
 * NodeForIA is a fork originally based on ThingsBoard Community Edition 4.3.1.
 * NodeForIA-specific modifications are maintained by Diego López Ródenas.
 * Original upstream copyright and license notices remain applicable.
 * NodeForIA modifications are distributed under the Apache License, Version 2.0.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * Copyright © 2016-2026 The Thingsboard Authors
 */
// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.section.SectionService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link EdgeSectionScopeService}.
 *
 * Covers all decision branches of isTargetEdgeInScope:
 * - source sin seccion             → siempre en scope (true)
 * - target sin seccion             → fuera de scope (false)
 * - customers distintos            → fuera de scope (false)
 * - target en el mismo nodo raiz   → en scope (true)
 * - target en nodo hijo            → en scope (true)
 * - target en nodo hermano del raiz → fuera de scope (false)
 * - arbol plano (sin hijos)        → solo el raiz en scope (true/false)
 * - arbol multicapa                → nieto en scope (true)
 */
@ExtendWith(MockitoExtension.class)
class EdgeSectionScopeServiceTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001"));
    private static final CustomerId CUSTOMER_A = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000001"));
    private static final CustomerId CUSTOMER_B = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000002"));

    // IDs de secciones (raiz, hijo, nieto, hermano-raiz)
    private static final SectionId SEC_ROOT    = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000001"));
    private static final SectionId SEC_CHILD   = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000002"));
    private static final SectionId SEC_GRANDCHILD = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000003"));
    private static final SectionId SEC_SIBLING = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000004"));

    @Mock
    private SectionService sectionService;

    @InjectMocks
    private EdgeSectionScopeService service;

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Edge buildEdge(CustomerId customerId, SectionId sectionId) {
        Edge edge = new Edge();
        edge.setId(new EdgeId(UUID.randomUUID()));
        edge.setTenantId(TENANT_ID);
        edge.setCustomerId(customerId);
        edge.setSectionId(sectionId);
        return edge;
    }

    /**
     * Construye un arbol: ROOT → CHILD → GRANDCHILD, y SIBLING como raiz alternativa.
     */
    private List<Section> buildTree() {
        Section root = new Section(SEC_ROOT);
        root.setTenantId(TENANT_ID);
        root.setCustomerId(CUSTOMER_A);
        root.setParentSectionId(null);
        root.setName("Root");

        Section child = new Section(SEC_CHILD);
        child.setTenantId(TENANT_ID);
        child.setCustomerId(CUSTOMER_A);
        child.setParentSectionId(SEC_ROOT);
        child.setName("Child");

        Section grandchild = new Section(SEC_GRANDCHILD);
        grandchild.setTenantId(TENANT_ID);
        grandchild.setCustomerId(CUSTOMER_A);
        grandchild.setParentSectionId(SEC_CHILD);
        grandchild.setName("Grandchild");

        Section sibling = new Section(SEC_SIBLING);
        sibling.setTenantId(TENANT_ID);
        sibling.setCustomerId(CUSTOMER_A);
        sibling.setParentSectionId(null);
        sibling.setName("Sibling root");

        return List.of(root, child, grandchild, sibling);
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------

    @Test
    void deletedScopeDoesNotGrantAccessEvenWithMatchingIds() {
        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A)).thenReturn(List.of());
        assertThat(service.isTargetEdgeInScope(TENANT_ID, buildEdge(CUSTOMER_A, SEC_ROOT),
                buildEdge(CUSTOMER_A, SEC_ROOT))).isFalse();
    }

    @Test
    @DisplayName("source sin seccion → cualquier target en scope (comportamiento legacy)")
    void sourceWithoutSection_alwaysInScope() {
        Edge source = buildEdge(CUSTOMER_A, null);
        Edge target = buildEdge(CUSTOMER_A, SEC_CHILD);

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("source null → cualquier target en scope")
    void nullSource_alwaysInScope() {
        Edge target = buildEdge(CUSTOMER_A, SEC_CHILD);

        boolean result = service.isTargetEdgeInScope(TENANT_ID, null, target);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("target sin seccion → fuera de scope si source tiene seccion")
    void targetWithoutSection_outOfScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, null);

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("target null → fuera de scope")
    void nullTarget_outOfScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, null);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("customers distintos → fuera de scope")
    void differentCustomers_outOfScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_B, SEC_CHILD);

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("target en el mismo nodo raiz → en scope")
    void targetSameAsSourceSection_inScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, SEC_ROOT);

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(buildTree());

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("target en seccion hija directa → en scope")
    void targetInDirectChild_inScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, SEC_CHILD);

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(buildTree());

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("target en seccion nieta → en scope (subárbol transitivo)")
    void targetInGrandchild_inScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, SEC_GRANDCHILD);

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(buildTree());

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("target en seccion hermana del raiz → fuera de scope")
    void targetInSiblingRootSection_outOfScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, SEC_SIBLING);

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(buildTree());

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isFalse();
    }

    @Test
    void targetSectionMovedOutOfSourceSubtreeIsNoLongerInScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge target = buildEdge(CUSTOMER_A, SEC_CHILD);
        List<Section> initialTree = buildTree();
        List<Section> changedTree = buildTree();
        changedTree.stream()
                .filter(section -> SEC_CHILD.equals(section.getId()))
                .findFirst().orElseThrow()
                .setParentSectionId(SEC_SIBLING);
        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(initialTree, changedTree);

        assertThat(service.isTargetEdgeInScope(TENANT_ID, source, target)).isTrue();
        assertThat(service.isTargetEdgeInScope(TENANT_ID, source, target)).isFalse();
    }

    @Test
    @DisplayName("source es hijo, target es padre → fuera de scope (subárbol no incluye ancestros)")
    void targetIsAncestorOfSource_outOfScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_CHILD);
        Edge target = buildEdge(CUSTOMER_A, SEC_ROOT);

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(buildTree());

        boolean result = service.isTargetEdgeInScope(TENANT_ID, source, target);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("arbol vacio → solo la propia seccion raiz en scope")
    void emptyTree_onlyRootInScope() {
        Edge source = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge targetSameSection = buildEdge(CUSTOMER_A, SEC_ROOT);
        Edge targetOtherSection = buildEdge(CUSTOMER_A, SEC_CHILD);

        Section onlyRoot = new Section(SEC_ROOT);
        onlyRoot.setTenantId(TENANT_ID);
        onlyRoot.setCustomerId(CUSTOMER_A);
        onlyRoot.setParentSectionId(null);
        onlyRoot.setName("Only");

        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_A))
                .thenReturn(List.of(onlyRoot));

        assertThat(service.isTargetEdgeInScope(TENANT_ID, source, targetSameSection)).isTrue();
        assertThat(service.isTargetEdgeInScope(TENANT_ID, source, targetOtherSection)).isFalse();
    }
}
