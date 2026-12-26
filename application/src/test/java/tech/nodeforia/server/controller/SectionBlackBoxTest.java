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
package tech.nodeforia.server.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.Tenant;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DaoSqlTest
public class SectionBlackBoxTest extends AbstractControllerTest {

    private Tenant savedTenant;
    private User tenantAdmin;
    private Customer customer;

    @Before
    public void beforeTest() throws Exception {
        loginSysAdmin();

        Tenant tenant = new Tenant();
        tenant.setTitle("Section Tenant");
        savedTenant = saveTenant(tenant);
        Assert.assertNotNull(savedTenant);

        tenantAdmin = new User();
        tenantAdmin.setAuthority(Authority.TENANT_ADMIN);
        tenantAdmin.setTenantId(savedTenant.getId());
        tenantAdmin.setEmail("section-admin@nodeforia.tech");
        tenantAdmin = createUserAndLogin(tenantAdmin, "testPassword1");

        customer = new Customer();
        customer.setTitle("Section Customer");
        customer = doPost("/api/customer", customer, Customer.class);
        Assert.assertNotNull(customer);

        customerId = customer.getId();
    }

    @Test
    public void readOnlyRolesCannotManageSections() throws Exception {
        Section section = new Section();
        section.setCustomerId(customer.getId());
        section.setName("Restricted");
        for (var role : List.of(tech.nodeforia.server.common.data.security.UserRole.CUSTOMER_VIEWER,
                tech.nodeforia.server.common.data.security.UserRole.CUSTOMER_OPERATOR)) {
            User user = new User();
            user.setTenantId(savedTenant.getId());
            user.setCustomerId(customer.getId());
            user.setEmail(role.name().toLowerCase() + "@example.org");
            user.setAuthority(Authority.CUSTOMER_USER);
            user.setUserRole(role);
            createUserAndLogin(user, "testPassword1");
            doPost("/api/section", section).andExpect(status().isForbidden());
            loginUser(tenantAdmin.getEmail(), "testPassword1");
        }
    }

    @Test
    public void testCreateRootSection() throws Exception {
        Section section = new Section();
        section.setName("Root Section");
        section.setCustomerId(customer.getId());

        Section saved = doPost("/api/section", section, Section.class);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getParentSectionId()).isNull();
    }

    @Test
    public void testCreateSubsection() throws Exception {
        Section root = new Section();
        root.setName("Root Section");
        root.setCustomerId(customer.getId());
        root = doPost("/api/section", root, Section.class);

        Section child = new Section();
        child.setName("Child Section");
        child.setCustomerId(customer.getId());
        child.setParentSectionId(root.getId());

        Section savedChild = doPost("/api/section", child, Section.class);

        assertThat(savedChild.getParentSectionId()).isEqualTo(root.getId());
    }

    @Test
    public void testUpdateSectionName() throws Exception {
        Section section = new Section();
        section.setName("Original Name");
        section.setCustomerId(customer.getId());
        section = doPost("/api/section", section, Section.class);

        section.setName("Updated Name");
        doPost("/api/section", section, Section.class);

        Section found = doGet("/api/section/" + section.getId().getId(), Section.class);
        assertThat(found.getName()).isEqualTo("Updated Name");
    }

    @Test
    public void testMoveSectionToAnotherParent() throws Exception {
        Section root1 = new Section();
        root1.setName("Root1");
        root1.setCustomerId(customer.getId());
        root1 = doPost("/api/section", root1, Section.class);

        Section root2 = new Section();
        root2.setName("Root2");
        root2.setCustomerId(customer.getId());
        root2 = doPost("/api/section", root2, Section.class);

        Section child = new Section();
        child.setName("Child");
        child.setCustomerId(customer.getId());
        child.setParentSectionId(root1.getId());
        child = doPost("/api/section", child, Section.class);

        child.setParentSectionId(root2.getId());
        doPost("/api/section", child, Section.class);

        List<Section> tree = doGetTyped("/api/customer/" + customer.getId().getId() + "/sections/tree", new TypeReference<List<Section>>() {
        });

        SectionId childId = child.getId();
        SectionId newParentId = root2.getId();
        assertThat(tree).anyMatch(s -> s.getId().equals(childId) && s.getParentSectionId().equals(newParentId));
    }

    @Test
    public void testRejectCycleWhenMovingSection() throws Exception {
        Section root = new Section();
        root.setName("Root");
        root.setCustomerId(customer.getId());
        root = doPost("/api/section", root, Section.class);

        Section child = new Section();
        child.setName("Child");
        child.setCustomerId(customer.getId());
        child.setParentSectionId(root.getId());
        child = doPost("/api/section", child, Section.class);

        Section grandChild = new Section();
        grandChild.setName("GrandChild");
        grandChild.setCustomerId(customer.getId());
        grandChild.setParentSectionId(child.getId());
        grandChild = doPost("/api/section", grandChild, Section.class);

        root.setParentSectionId(grandChild.getId());
        doPost("/api/section", root, Section.class, status().isBadRequest());
    }

    @Test
    public void testDeleteEmptySection() throws Exception {
        Section section = new Section();
        section.setName("ToDelete");
        section.setCustomerId(customer.getId());
        section = doPost("/api/section", section, Section.class);

        doDelete("/api/section/" + section.getId().getId()).andExpect(status().isOk());

        doGet("/api/section/" + section.getId().getId(), Section.class, status().isNotFound());
    }

    @Test
    public void testRejectDeleteSectionWithChildren() throws Exception {
        Section root = new Section();
        root.setName("Root");
        root.setCustomerId(customer.getId());
        root = doPost("/api/section", root, Section.class);

        Section child = new Section();
        child.setName("Child");
        child.setCustomerId(customer.getId());
        child.setParentSectionId(root.getId());
        child = doPost("/api/section", child, Section.class);

        doDelete("/api/section/" + root.getId().getId()).andExpect(status().isBadRequest());
    }
}
