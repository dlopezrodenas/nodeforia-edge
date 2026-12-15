// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.client;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.thingsboard.client.ApiException;
import org.thingsboard.client.model.Dashboard;
import org.thingsboard.client.model.DashboardInfo;
import org.thingsboard.client.model.PageDataDashboardInfo;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static tech.nodeforia.server.dao.customer.CustomerServiceImpl.PUBLIC_CUSTOMER_ADDITIONAL_INFO_JSON;
import static tech.nodeforia.server.dao.customer.CustomerServiceImpl.PUBLIC_CUSTOMER_TITLE;

@DaoSqlTest
public class DashboardApiClientTest extends AbstractApiClientTest {

    @Autowired
    private CustomerService customerService;

    @Test
    public void testDashboardLifecycle() throws Exception {
        long timestamp = System.currentTimeMillis();

        // create 20 dashboards
        for (int i = 0; i < 20; i++) {
            Dashboard dashboard = new Dashboard();
            String dashboardTitle = ((i % 2 == 0) ? TEST_PREFIX : TEST_PREFIX_2) + timestamp + "_" + i;
            dashboard.setTitle(dashboardTitle);

            client.saveDashboard(dashboard, null);
        }

        // find all, check count
        PageDataDashboardInfo allDashboards = client.getTenantDashboards(100, 0, null, null, null, null);
        assertNotNull(allDashboards);
        assertNotNull(allDashboards.getData());
        int initialSize = allDashboards.getData().size();
        assertEquals("Expected 20 dashboards, but got " + initialSize, 20, initialSize);

        List<DashboardInfo> createdDashboards = allDashboards.getData();

        // find all with search text, check count
        PageDataDashboardInfo filteredDashboards = client.getTenantDashboards(100, 0, null, TEST_PREFIX_2, null, null);
        assertEquals("Expected exactly 10 dashboards matching prefix", 10, filteredDashboards.getData().size());

        // find by id
        DashboardInfo searchDashboard = createdDashboards.get(10);
        DashboardInfo fetchedDashboard = client.getDashboardInfoById(searchDashboard.getId().getId().toString());
        assertEquals(searchDashboard.getTitle(), fetchedDashboard.getTitle());

        // update dashboard
        Dashboard dashboardToUpdate = new Dashboard();
        dashboardToUpdate.setId(fetchedDashboard.getId());
        dashboardToUpdate.setTitle(fetchedDashboard.getTitle() + "_updated");
        dashboardToUpdate.setVersion(fetchedDashboard.getVersion());
        client.saveDashboard(dashboardToUpdate, null);

        DashboardInfo updatedDashboard = client.getDashboardInfoById(fetchedDashboard.getId().getId().toString());
        assertEquals(fetchedDashboard.getTitle() + "_updated", updatedDashboard.getTitle());

        // assign dashboard to customer and verify
        String customerId = savedClientCustomer.getId().getId().toString();
        String dashboardId = createdDashboards.get(0).getId().getId().toString();
        client.assignDashboardToCustomer(customerId, dashboardId);

        PageDataDashboardInfo customerDashboards = client.getCustomerDashboards(customerId, 100, 0, null, null, null, null);
        assertEquals(1, customerDashboards.getData().size());
        assertEquals(createdDashboards.get(0).getTitle(), customerDashboards.getData().get(0).getTitle());

        // unassign dashboard from customer
        client.unassignDashboardFromCustomer(customerId, dashboardId);
        PageDataDashboardInfo dashboardsAfterUnassign = client.getCustomerDashboards(customerId, 100, 0, null, null, null, null);
        assertEquals(0, dashboardsAfterUnassign.getData().size());

        // Edge cannot create a public customer locally; seed the customer that cloud sync would deliver.
        ApiException missingPublicCustomer = assertThrows(ApiException.class, () -> client.assignDashboardToPublicCustomer(dashboardId));
        assertEquals(500, missingPublicCustomer.getCode());
        assertTrue(missingPublicCustomer.getMessage().contains("Unable to create public customer on edge"));
        Customer publicCustomer = new Customer();
        publicCustomer.setTenantId(new TenantId(savedClientTenant.getId().getId()));
        publicCustomer.setTitle(PUBLIC_CUSTOMER_TITLE);
        publicCustomer.setAdditionalInfo(PUBLIC_CUSTOMER_ADDITIONAL_INFO_JSON.deepCopy());
        publicCustomer = customerService.saveCustomer(publicCustomer, false);

        client.assignDashboardToPublicCustomer(dashboardId);
        DashboardInfo publicDashboard = client.getDashboardInfoById(dashboardId);
        assertNotNull(publicDashboard.getAssignedCustomers());
        assertEquals(1, publicDashboard.getAssignedCustomers().size());
        String publicCustomerId = publicCustomer.getId().getId().toString();
        assertEquals(dashboardId, client.getCustomerDashboards(publicCustomerId, 100, 0, null, null, null, null)
                .getData().get(0).getId().getId().toString());

        // remove public access
        client.unassignDashboardFromPublicCustomer(dashboardId);
        assertTrue(client.getCustomerDashboards(publicCustomerId, 100, 0, null, null, null, null).getData().isEmpty());

        // delete dashboard
        UUID dashboardToDeleteId = createdDashboards.get(0).getId().getId();
        client.deleteDashboard(dashboardToDeleteId.toString());

        // verify deletion
        PageDataDashboardInfo dashboardsAfterDelete = client.getTenantDashboards(100, 0, null, null, null, null);
        assertEquals(initialSize - 1, dashboardsAfterDelete.getData().size());

        assertReturns404(() ->
                client.getDashboardInfoById(dashboardToDeleteId.toString())
        );
    }

    @Test
    public void testGetServerTime() throws Exception {
        Long serverTime = client.getServerTime();
        assertNotNull(serverTime);
    }

    @Test
    public void testGetMaxDatapointsLimit() throws Exception {
        Long maxDatapointsLimit = client.getMaxDatapointsLimit();
        assertNotNull(maxDatapointsLimit);
    }

}
