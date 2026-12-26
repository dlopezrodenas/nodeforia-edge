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
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.DashboardInfo;
import tech.nodeforia.server.common.data.DashboardSectionAssignment;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.EntityViewInfo;
import tech.nodeforia.server.common.data.Tenant;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.relation.EntityRelation;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.kv.StringDataEntry;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DaoSqlTest
public class SectionScopedAccessBlackBoxTest extends AbstractControllerTest {

    private static final String SCOPED_TENANT_ADMIN_EMAIL = "scoped-admin@nodeforia.tech";
    private static final String SCOPED_TENANT_ADMIN_PASSWORD = "testPassword1";
    private static final String PARENT_USER_PASSWORD = "parentPassword1";
    private static final String CHILD_USER_PASSWORD = "childPassword1";
    private static final String SIBLING_USER_PASSWORD = "siblingPassword1";
    private static final String MULTI_SECTION_USER_PASSWORD = "multiSectionPassword1";

    private Tenant savedTenant;
    private Customer customer;
    private Section parentSection;
    private Section childSection;
    private Section siblingSection;
    private Asset parentAsset;
    private Asset childAsset;
    private Asset siblingAsset;
    private Asset multiSectionAsset;
    private Device parentDevice;
    private Device childDevice;
    private Device siblingDevice;
    private Device multiSectionDevice;
    private EntityView parentEntityView;
    private EntityView childEntityView;
    private EntityView siblingEntityView;
    private EntityView multiSectionEntityView;
    private Dashboard parentDashboard;
    private Dashboard childDashboard;
    private Dashboard siblingDashboard;
    private Dashboard multiSectionDashboard;
    private User parentCustomerUser;
    private User childCustomerUser;
    private User siblingCustomerUser;
    private User multiSectionCustomerUser;

    @Before
    public void beforeTest() throws Exception {
        loginSysAdmin();

        Tenant tenant = new Tenant();
        tenant.setTitle("Scoped Tenant");
        savedTenant = saveTenant(tenant);
        Assert.assertNotNull(savedTenant);

        User tenantAdmin = new User();
        tenantAdmin.setAuthority(Authority.TENANT_ADMIN);
        tenantAdmin.setTenantId(savedTenant.getId());
        tenantAdmin.setEmail(SCOPED_TENANT_ADMIN_EMAIL);
        createUserAndLogin(tenantAdmin, SCOPED_TENANT_ADMIN_PASSWORD);

        customer = new Customer();
        customer.setTitle("Scoped Customer");
        customer = doPost("/api/customer", customer, Customer.class);
        Assert.assertNotNull(customer);
        customerId = customer.getId();

        parentSection = saveSection("Parent Section", null);
        childSection = saveSection("Child Section", parentSection.getId());
        siblingSection = saveSection("Sibling Section", parentSection.getId());

        parentAsset = saveAsset("Parent Asset", parentSection.getId());
        childAsset = saveAsset("Child Asset", childSection.getId());
        siblingAsset = saveAsset("Sibling Asset", siblingSection.getId());
        multiSectionAsset = saveAsset("Multi Asset", Set.of(childSection.getId(), siblingSection.getId()));
        parentDevice = saveDevice("Parent Device", parentSection.getId());
        childDevice = saveDevice("Child Device", childSection.getId());
        siblingDevice = saveDevice("Sibling Device", siblingSection.getId());
        multiSectionDevice = saveDevice("Multi Device", Set.of(childSection.getId(), siblingSection.getId()));

        postAttributes(parentAsset.getId(), AttributeScope.SERVER_SCOPE, new StringDataEntry("zone", "parent"));
        postAttributes(childAsset.getId(), AttributeScope.SERVER_SCOPE, new StringDataEntry("zone", "child"));
        postAttributes(siblingAsset.getId(), AttributeScope.SERVER_SCOPE, new StringDataEntry("zone", "sibling"));
        postAttributes(multiSectionAsset.getId(), AttributeScope.SERVER_SCOPE, new StringDataEntry("zone", "multi"));

        parentDashboard = saveDashboard("Parent Dashboard", parentSection.getId());
        childDashboard = saveDashboard("Child Dashboard", childSection.getId());
        siblingDashboard = saveDashboard("Sibling Dashboard", siblingSection.getId());
        multiSectionDashboard = saveDashboard("Multi Dashboard", Set.of(childSection.getId(), siblingSection.getId()));
        parentEntityView = saveEntityView("Parent Entity View", parentAsset.getId(), parentSection.getId());
        childEntityView = saveEntityView("Child Entity View", childAsset.getId(), childSection.getId());
        siblingEntityView = saveEntityView("Sibling Entity View", siblingAsset.getId(), siblingSection.getId());
        multiSectionEntityView = saveEntityView("Multi Entity View", multiSectionAsset.getId(),
                Set.of(childSection.getId(), siblingSection.getId()));

        loginScopedTenantAdmin();
        parentCustomerUser = createCustomerUser("parent-section-user@nodeforia.tech", parentSection.getId(), PARENT_USER_PASSWORD);
        loginScopedTenantAdmin();
        childCustomerUser = createCustomerUser("child-section-user@nodeforia.tech", childSection.getId(), CHILD_USER_PASSWORD);
        loginScopedTenantAdmin();
        siblingCustomerUser = createCustomerUser("sibling-section-user@nodeforia.tech", siblingSection.getId(), SIBLING_USER_PASSWORD);
        loginScopedTenantAdmin();
        multiSectionCustomerUser = createCustomerUser("multi-section-user@nodeforia.tech",
                Set.of(childSection.getId(), siblingSection.getId()), MULTI_SECTION_USER_PASSWORD);
        loginScopedTenantAdmin();
    }

    @After
    public void afterTest() throws Exception {
        loginSysAdmin();
        deleteTenant(savedTenant.getId());
    }

    @Test
    public void relationDirectionIsEnforcedOnBothEndpoints() throws Exception {
        for (String endpoint : List.of("/api/relation", "/api/v2/relation")) {
            doPost(endpoint, new EntityRelation(childAsset.getId(), childDevice.getId(), "Contains")).andExpect(status().isOk());
            doPost(endpoint, new EntityRelation(parentAsset.getId(), childDevice.getId(), "Contains")).andExpect(status().isOk());
            doPost(endpoint, new EntityRelation(childAsset.getId(), parentDevice.getId(), "Contains")).andExpect(status().isBadRequest());
            doPost(endpoint, new EntityRelation(childAsset.getId(), siblingDevice.getId(), "Contains")).andExpect(status().isBadRequest());
            doPost(endpoint, new EntityRelation(multiSectionAsset.getId(), siblingDevice.getId(), "Contains")).andExpect(status().isOk());
        }
    }

    @Test
    public void scopedAdministratorCannotEnumerateOrModifyOtherBranches() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);
        String path = "/api/customer/" + customer.getId().getId() + "/sections";
        List<Section> tree = doGetTyped(path + "/tree", new TypeReference<>() {});
        assertThat(tree).extracting(Section::getId).containsExactly(childSection.getId());
        PageData<Section> page = doGetTyped(path + "?pageSize=1&page=0&sortProperty=name&sortOrder=DESC&textSearch=section",
                new TypeReference<>() {});
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getData()).extracting(Section::getId).containsExactly(childSection.getId());
        doGet("/api/section/" + siblingSection.getId().getId()).andExpect(status().isForbidden());
        doDelete("/api/section/" + siblingSection.getId().getId()).andExpect(status().isForbidden());
        Section outside = new Section();
        outside.setName("Outside");
        outside.setCustomerId(customer.getId());
        outside.setParentSectionId(siblingSection.getId());
        doPost("/api/section", outside).andExpect(status().isForbidden());
        childEntityView.setSectionIds(Set.of(siblingSection.getId()));
        doPost("/api/entityView", childEntityView).andExpect(status().isForbidden());
        PageData<Device> devices = doGetTyped("/api/customer/" + customer.getId().getId()
                + "/devices?pageSize=1&page=1&sortProperty=name&sortOrder=ASC", new TypeReference<>() {});
        assertThat(devices.getTotalElements()).isEqualTo(2);
        assertThat(devices.getData()).extracting(Device::getId).containsExactly(multiSectionDevice.getId());
    }

    @Test
    public void testChildSectionUserCannotReadParentAssetOrItsAttributes() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        doGet("/api/asset/" + parentAsset.getId().getId()).andExpect(status().isForbidden());
        doGet("/api/asset/" + siblingAsset.getId().getId()).andExpect(status().isForbidden());

        Asset accessibleAsset = doGet("/api/asset/" + childAsset.getId().getId(), Asset.class);
        assertThat(accessibleAsset.getId()).isEqualTo(childAsset.getId());
        Asset accessibleMultiSectionAsset = doGet("/api/asset/" + multiSectionAsset.getId().getId(), Asset.class);
        assertThat(accessibleMultiSectionAsset.getId()).isEqualTo(multiSectionAsset.getId());

        doGetAsync("/api/plugins/telemetry/ASSET/" + parentAsset.getId().getId() + "/values/attributes?keys=zone")
                .andExpect(status().isForbidden());

        List<Map<String, Object>> childAttributes = doGetAsyncTyped(
                "/api/plugins/telemetry/ASSET/" + childAsset.getId().getId() + "/values/attributes?keys=zone",
                new TypeReference<List<Map<String, Object>>>() {
                });
        assertThat(childAttributes).extracting(attribute -> attribute.get("key")).containsExactly("zone");
        assertThat(childAttributes).extracting(attribute -> attribute.get("value")).containsExactly("child");

        List<Map<String, Object>> multiSectionAttributes = doGetAsyncTyped(
                "/api/plugins/telemetry/ASSET/" + multiSectionAsset.getId().getId() + "/values/attributes?keys=zone",
                new TypeReference<List<Map<String, Object>>>() {
                });
        assertThat(multiSectionAttributes).extracting(attribute -> attribute.get("key")).containsExactly("zone");
        assertThat(multiSectionAttributes).extracting(attribute -> attribute.get("value")).containsExactly("multi");
    }

    @Test
    public void testChildSectionUserAssetListContainsOnlyScopedAssets() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        PageData<Asset> assets = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/assets?pageSize=10&page=0",
                new TypeReference<PageData<Asset>>() {
                });

        assertThat(assets.getData()).extracting(Asset::getId)
                .containsExactlyInAnyOrder(childAsset.getId(), multiSectionAsset.getId());
    }

    @Test
    public void testChildSectionUserDashboardListContainsOnlyScopedDashboards() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        doGet("/api/dashboard/info/" + parentDashboard.getId().getId()).andExpect(status().isForbidden());

        PageData<DashboardInfo> dashboards = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/dashboards?pageSize=10&page=0",
                new TypeReference<PageData<DashboardInfo>>() {
                });

        assertThat(dashboards.getData()).extracting(DashboardInfo::getId)
                .containsExactlyInAnyOrder(childDashboard.getId(), multiSectionDashboard.getId());
    }

    @Test
    public void testChildSectionUserDeviceListContainsOnlyScopedDevices() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        doGet("/api/device/" + parentDevice.getId().getId()).andExpect(status().isForbidden());

        Device accessibleDevice = doGet("/api/device/" + childDevice.getId().getId(), Device.class);
        assertThat(accessibleDevice.getId()).isEqualTo(childDevice.getId());

        PageData<Device> devices = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/devices?pageSize=10&page=0",
                new TypeReference<PageData<Device>>() {
                });

        assertThat(devices.getData()).extracting(Device::getId)
                .containsExactlyInAnyOrder(childDevice.getId(), multiSectionDevice.getId());
    }

    @Test
    public void testChildSectionUserEntityViewListContainsOnlyScopedEntityViews() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        doGet("/api/entityView/" + parentEntityView.getId().getId()).andExpect(status().isForbidden());

        EntityView accessibleEntityView = doGet("/api/entityView/" + childEntityView.getId().getId(), EntityView.class);
        assertThat(accessibleEntityView.getId()).isEqualTo(childEntityView.getId());

        PageData<EntityViewInfo> entityViews = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/entityViewInfos?pageSize=10&page=0",
                new TypeReference<PageData<EntityViewInfo>>() {
                });

        assertThat(entityViews.getData()).extracting(EntityViewInfo::getId)
                .containsExactlyInAnyOrder(childEntityView.getId(), multiSectionEntityView.getId());
    }

    @Test
    public void testChildSectionUserCanOnlyReadUsersFromOwnScopedSections() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        doGet("/api/user/" + parentCustomerUser.getId().getId()).andExpect(status().isForbidden());

        List<User> users = doGetTyped(
                "/api/users/list?userIds=" + parentCustomerUser.getId().getId() + "," + childCustomerUser.getId().getId()
                        + "," + siblingCustomerUser.getId().getId() + "," + multiSectionCustomerUser.getId().getId(),
                new TypeReference<List<User>>() {
                });

        assertThat(users).extracting(User::getId)
                .containsExactlyInAnyOrder(childCustomerUser.getId(), multiSectionCustomerUser.getId());
    }

    @Test
    public void testParentSectionUserCanReadResourcesFromDescendantSections() throws Exception {
        loginUser(parentCustomerUser.getEmail(), PARENT_USER_PASSWORD);

        PageData<Asset> assets = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/assets?pageSize=10&page=0",
                new TypeReference<PageData<Asset>>() {
                });
        assertThat(assets.getData()).extracting(Asset::getId)
                .containsExactlyInAnyOrder(parentAsset.getId(), childAsset.getId(), siblingAsset.getId(), multiSectionAsset.getId());

        PageData<Device> devices = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/devices?pageSize=10&page=0",
                new TypeReference<PageData<Device>>() {
                });
        assertThat(devices.getData()).extracting(Device::getId)
                .containsExactlyInAnyOrder(parentDevice.getId(), childDevice.getId(), siblingDevice.getId(), multiSectionDevice.getId());

        PageData<DashboardInfo> dashboards = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/dashboards?pageSize=10&page=0",
                new TypeReference<PageData<DashboardInfo>>() {
                });
        assertThat(dashboards.getData()).extracting(DashboardInfo::getId)
                .containsExactlyInAnyOrder(parentDashboard.getId(), childDashboard.getId(), siblingDashboard.getId(), multiSectionDashboard.getId());

        PageData<EntityViewInfo> entityViews = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/entityViewInfos?pageSize=10&page=0",
                new TypeReference<PageData<EntityViewInfo>>() {
                });
        assertThat(entityViews.getData()).extracting(EntityViewInfo::getId)
                .containsExactlyInAnyOrder(parentEntityView.getId(), childEntityView.getId(), siblingEntityView.getId(), multiSectionEntityView.getId());

        List<User> users = doGetTyped(
                "/api/users/list?userIds=" + parentCustomerUser.getId().getId() + "," + childCustomerUser.getId().getId()
                        + "," + siblingCustomerUser.getId().getId() + "," + multiSectionCustomerUser.getId().getId(),
                new TypeReference<List<User>>() {
                });
        assertThat(users).extracting(User::getId)
                .containsExactlyInAnyOrder(parentCustomerUser.getId(), childCustomerUser.getId(),
                        siblingCustomerUser.getId(), multiSectionCustomerUser.getId());
    }

    @Test
    public void testMultiSectionUserSeesUnionOfSiblingScopesButNotParentScope() throws Exception {
        loginUser(multiSectionCustomerUser.getEmail(), MULTI_SECTION_USER_PASSWORD);

        doGet("/api/asset/" + parentAsset.getId().getId()).andExpect(status().isForbidden());
        doGet("/api/dashboard/info/" + parentDashboard.getId().getId()).andExpect(status().isForbidden());
        doGet("/api/user/" + parentCustomerUser.getId().getId()).andExpect(status().isForbidden());

        PageData<Asset> assets = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/assets?pageSize=10&page=0",
                new TypeReference<PageData<Asset>>() {
                });
        assertThat(assets.getData()).extracting(Asset::getId)
                .containsExactlyInAnyOrder(childAsset.getId(), siblingAsset.getId(), multiSectionAsset.getId());

        PageData<Device> devices = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/devices?pageSize=10&page=0",
                new TypeReference<PageData<Device>>() {
                });
        assertThat(devices.getData()).extracting(Device::getId)
                .containsExactlyInAnyOrder(childDevice.getId(), siblingDevice.getId(), multiSectionDevice.getId());

        PageData<DashboardInfo> dashboards = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/dashboards?pageSize=10&page=0",
                new TypeReference<PageData<DashboardInfo>>() {
                });
        assertThat(dashboards.getData()).extracting(DashboardInfo::getId)
                .containsExactlyInAnyOrder(childDashboard.getId(), siblingDashboard.getId(), multiSectionDashboard.getId());

        PageData<EntityViewInfo> entityViews = doGetTyped(
                "/api/customer/" + customer.getId().getId() + "/entityViewInfos?pageSize=10&page=0",
                new TypeReference<PageData<EntityViewInfo>>() {
                });
        assertThat(entityViews.getData()).extracting(EntityViewInfo::getId)
                .containsExactlyInAnyOrder(childEntityView.getId(), siblingEntityView.getId(), multiSectionEntityView.getId());

        List<User> users = doGetTyped(
                "/api/users/list?userIds=" + parentCustomerUser.getId().getId() + "," + childCustomerUser.getId().getId()
                        + "," + siblingCustomerUser.getId().getId() + "," + multiSectionCustomerUser.getId().getId(),
                new TypeReference<List<User>>() {
                });
        assertThat(users).extracting(User::getId)
                .containsExactlyInAnyOrder(childCustomerUser.getId(), siblingCustomerUser.getId(), multiSectionCustomerUser.getId());
    }

    @Test
    public void testMultiSectionDeviceIsVisibleFromBothAssignedSiblingSections() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);
        Device deviceFromChildScope = doGet("/api/device/" + multiSectionDevice.getId().getId(), Device.class);
        assertThat(deviceFromChildScope.getId()).isEqualTo(multiSectionDevice.getId());

        loginUser(siblingCustomerUser.getEmail(), SIBLING_USER_PASSWORD);
        Device deviceFromSiblingScope = doGet("/api/device/" + multiSectionDevice.getId().getId(), Device.class);
        assertThat(deviceFromSiblingScope.getId()).isEqualTo(multiSectionDevice.getId());

        List<User> users = doGetTyped(
                "/api/users/list?userIds=" + childCustomerUser.getId().getId() + "," + siblingCustomerUser.getId().getId()
                        + "," + multiSectionCustomerUser.getId().getId(),
                new TypeReference<List<User>>() {
                });
        assertThat(users).extracting(User::getId)
                .containsExactlyInAnyOrder(siblingCustomerUser.getId(), multiSectionCustomerUser.getId());
    }

    @Test
    public void testMultiSectionResourcesAreVisibleFromBothAssignedSiblingSections() throws Exception {
        loginUser(childCustomerUser.getEmail(), CHILD_USER_PASSWORD);

        Asset childScopedAsset = doGet("/api/asset/" + multiSectionAsset.getId().getId(), Asset.class);
        assertThat(childScopedAsset.getId()).isEqualTo(multiSectionAsset.getId());
        DashboardInfo childScopedDashboard = doGet("/api/dashboard/info/" + multiSectionDashboard.getId().getId(), DashboardInfo.class);
        assertThat(childScopedDashboard.getId()).isEqualTo(multiSectionDashboard.getId());
        EntityView childScopedEntityView = doGet("/api/entityView/" + multiSectionEntityView.getId().getId(), EntityView.class);
        assertThat(childScopedEntityView.getId()).isEqualTo(multiSectionEntityView.getId());

        loginUser(siblingCustomerUser.getEmail(), SIBLING_USER_PASSWORD);

        Asset siblingScopedAsset = doGet("/api/asset/" + multiSectionAsset.getId().getId(), Asset.class);
        assertThat(siblingScopedAsset.getId()).isEqualTo(multiSectionAsset.getId());
        DashboardInfo siblingScopedDashboard = doGet("/api/dashboard/info/" + multiSectionDashboard.getId().getId(), DashboardInfo.class);
        assertThat(siblingScopedDashboard.getId()).isEqualTo(multiSectionDashboard.getId());
        EntityView siblingScopedEntityView = doGet("/api/entityView/" + multiSectionEntityView.getId().getId(), EntityView.class);
        assertThat(siblingScopedEntityView.getId()).isEqualTo(multiSectionEntityView.getId());
    }

    private Section saveSection(String name, SectionId parentSectionId) throws Exception {
        Section section = new Section();
        section.setName(name);
        section.setCustomerId(customer.getId());
        section.setParentSectionId(parentSectionId);
        return doPost("/api/section", section, Section.class);
    }

    private Asset saveAsset(String name, SectionId sectionId) throws Exception {
        return saveAsset(name, Set.of(sectionId));
    }

    private Asset saveAsset(String name, Set<SectionId> sectionIds) throws Exception {
        Asset asset = new Asset();
        asset.setName(name);
        asset.setType("default");
        asset.setCustomerId(customer.getId());
        asset.setSectionIds(sectionIds);
        return doPost("/api/asset", asset, Asset.class);
    }

    private Dashboard saveDashboard(String title, SectionId sectionId) throws Exception {
        return saveDashboard(title, Set.of(sectionId));
    }

    private Dashboard saveDashboard(String title, Set<SectionId> sectionIds) throws Exception {
        Dashboard dashboard = new Dashboard();
        dashboard.setTitle(title);
        dashboard = doPost("/api/dashboard", dashboard, Dashboard.class);
        dashboard = doPost("/api/dashboard/" + dashboard.getId().getId() + "/customers/add",
                new String[]{customer.getId().getId().toString()}, Dashboard.class);

        DashboardSectionAssignment assignment = new DashboardSectionAssignment();
        assignment.setCustomerId(customer.getId());
        assignment.setSectionIds(sectionIds);
        dashboard.setSectionAssignments(List.of(assignment));
        return doPost("/api/dashboard", dashboard, Dashboard.class);
    }

    private Device saveDevice(String name, SectionId sectionId) throws Exception {
        return saveDevice(name, Set.of(sectionId));
    }

    private Device saveDevice(String name, Set<SectionId> sectionIds) throws Exception {
        Device device = new Device();
        device.setName(name);
        device.setType("default");
        device.setCustomerId(customer.getId());
        device.setSectionIds(sectionIds);
        return doPost("/api/device", device, Device.class);
    }

    private EntityView saveEntityView(String name, EntityId entityId, SectionId sectionId) throws Exception {
        return saveEntityView(name, entityId, Set.of(sectionId));
    }

    private EntityView saveEntityView(String name, EntityId entityId, Set<SectionId> sectionIds) throws Exception {
        EntityView entityView = new EntityView();
        entityView.setName(name);
        entityView.setType("default");
        entityView.setEntityId(entityId);
        entityView.setCustomerId(customer.getId());
        entityView.setSectionIds(sectionIds);
        return doPost("/api/entityView", entityView, EntityView.class);
    }

    private User createCustomerUser(String email, SectionId sectionId, String password) throws Exception {
        return createCustomerUser(email, Set.of(sectionId), password);
    }

    private User createCustomerUser(String email, Set<SectionId> sectionIds, String password) throws Exception {
        User user = new User();
        user.setAuthority(Authority.CUSTOMER_USER);
        user.setTenantId(savedTenant.getId());
        user.setCustomerId(customer.getId());
        user.setEmail(email);
        user.setSectionIds(sectionIds);
        return createUserAndLogin(user, password);
    }

    private void loginScopedTenantAdmin() throws Exception {
        loginUser(SCOPED_TENANT_ADMIN_EMAIL, SCOPED_TENANT_ADMIN_PASSWORD);
    }
}
