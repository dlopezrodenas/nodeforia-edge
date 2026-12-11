// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.apiusage;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import tech.nodeforia.server.common.data.ApiUsageRecordKey;
import tech.nodeforia.server.common.data.ApiUsageState;
import tech.nodeforia.server.common.data.ApiUsageStateValue;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.SaveDeviceWithCredentialsRequest;
import tech.nodeforia.server.common.data.Tenant;
import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.DeviceCredentials;
import tech.nodeforia.server.common.data.security.DeviceCredentialsType;
import tech.nodeforia.server.common.data.tenant.profile.DefaultTenantProfileConfiguration;
import tech.nodeforia.server.common.data.tenant.profile.TenantProfileData;
import tech.nodeforia.server.common.stats.TbApiUsageReportClient;
import tech.nodeforia.server.controller.AbstractControllerTest;
import tech.nodeforia.server.controller.TbUrlConstants;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.dao.usagerecord.ApiUsageStateService;

import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DaoSqlTest
@TestPropertySource(properties = {
        "usage.stats.report.enabled=true",
        "usage.stats.report.interval=2",
        "usage.stats.report.urgent_interval=1",
        "usage.stats.gauge_report_interval=1",
})
public class ApiUsageTest extends AbstractControllerTest {

    private Tenant savedTenant;
    private User tenantAdmin;

    private static final int MAX_DP_ENABLE_VALUE = 12;
    private static final int MAX_SMS_ENABLE_VALUE = 10;
    private static final double WARN_THRESHOLD_VALUE = 0.5;
    @Autowired
    private ApiUsageStateService apiUsageStateService;
    @Autowired
    private TbApiUsageReportClient apiUsageReportClient;

    @Before
    public void beforeTest() throws Exception {
        loginSysAdmin();

        TenantProfile tenantProfile = createTenantProfile();
        TenantProfile savedTenantProfile = doPost("/api/tenantProfile", tenantProfile, TenantProfile.class);
        assertNotNull(savedTenantProfile);

        Tenant tenant = new Tenant();
        tenant.setTitle("My tenant");
        tenant.setTenantProfileId(savedTenantProfile.getId());
        savedTenant = saveTenant(tenant);
        tenantId = savedTenant.getId();
        assertNotNull(savedTenant);

        tenantAdmin = new User();
        tenantAdmin.setAuthority(Authority.TENANT_ADMIN);
        tenantAdmin.setTenantId(savedTenant.getId());
        tenantAdmin.setEmail("tenant2@thingsboard.org");

        tenantAdmin = createUserAndLogin(tenantAdmin, "testPassword1");
    }

    @Test
    public void testDbStorageApiUsage() throws Exception {
        Device device = createDevice();
        assertNotNull(device);
        String telemetryPayload = "{\"temperature\":25, \"humidity\":60}";
        String url = TbUrlConstants.TELEMETRY_URL_PREFIX + "/DEVICE/" + device.getId() + "/timeseries/ANY";

        long VALUE_WARNING = (long) (MAX_DP_ENABLE_VALUE * WARN_THRESHOLD_VALUE) / 2;

        for (int i = 0; i < VALUE_WARNING; i++) {
            doPostAsync(url, telemetryPayload, String.class, status().isOk());
        }

        await().atMost(TIMEOUT, TimeUnit.SECONDS).untilAsserted(() ->
                assertEquals(ApiUsageStateValue.WARNING, getUsageState().getDbStorageState()));

        long VALUE_DISABLE = (long) (MAX_DP_ENABLE_VALUE - (MAX_DP_ENABLE_VALUE * WARN_THRESHOLD_VALUE)) / 2;

        for (int i = 0; i < VALUE_DISABLE; i++) {
            doPostAsync(url, telemetryPayload, String.class, status().isOk());
        }

        await().atMost(TIMEOUT, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    assertEquals(ApiUsageStateValue.DISABLED, getUsageState().getDbStorageState());
                });
    }

    @Test
    public void testSmsApiUsage() {
        long smsWarnThreshold = (long) (MAX_SMS_ENABLE_VALUE * WARN_THRESHOLD_VALUE);

        for (int i = 0; i < smsWarnThreshold; i++) {
            apiUsageReportClient.report(tenantId, null, ApiUsageRecordKey.SMS_EXEC_COUNT);
        }

        await().atMost(TIMEOUT, TimeUnit.SECONDS).untilAsserted(() ->
                assertEquals(ApiUsageStateValue.WARNING, getUsageState().getSmsExecState()));

        long smsDisableCount = MAX_SMS_ENABLE_VALUE - smsWarnThreshold;

        for (int i = 0; i < smsDisableCount; i++) {
            apiUsageReportClient.report(tenantId, null, ApiUsageRecordKey.SMS_EXEC_COUNT);
        }

        await().atMost(TIMEOUT, TimeUnit.SECONDS).untilAsserted(() ->
                assertEquals(ApiUsageStateValue.DISABLED, getUsageState().getSmsExecState()));
    }

    private ApiUsageState getUsageState() {
        return apiUsageStateService.findTenantApiUsageState(tenantId);
    }

    private TenantProfile createTenantProfile() {
        TenantProfile tenantProfile = new TenantProfile();
        tenantProfile.setName("Tenant Profile");
        tenantProfile.setDescription("Tenant Profile" + " Test");

        TenantProfileData tenantProfileData = new TenantProfileData();
        DefaultTenantProfileConfiguration config = DefaultTenantProfileConfiguration.builder()
                .maxDPStorageDays(MAX_DP_ENABLE_VALUE)
                .maxSms(MAX_SMS_ENABLE_VALUE)
                .smsEnabled(true)
                .warnThreshold(WARN_THRESHOLD_VALUE)
                .build();

        tenantProfileData.setConfiguration(config);
        tenantProfile.setProfileData(tenantProfileData);
        return tenantProfile;
    }

    private Device createDevice() throws Exception {
        String testToken = "TEST_TOKEN";

        Device device = new Device();
        device.setName("My device");
        device.setType("default");
        device.setTenantId(tenantId);

        DeviceCredentials deviceCredentials = new DeviceCredentials();
        deviceCredentials.setCredentialsType(DeviceCredentialsType.ACCESS_TOKEN);
        deviceCredentials.setCredentialsId(testToken);

        SaveDeviceWithCredentialsRequest saveRequest = new SaveDeviceWithCredentialsRequest(device, deviceCredentials);

        return readResponse(doPost("/api/device-with-credentials", saveRequest).andExpect(status().isOk()), Device.class);
    }

}
