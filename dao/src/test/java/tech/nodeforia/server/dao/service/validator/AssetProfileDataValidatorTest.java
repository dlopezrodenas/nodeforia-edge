// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tech.nodeforia.server.common.data.asset.AssetProfile;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.asset.AssetProfileDao;
import tech.nodeforia.server.dao.asset.AssetProfileService;
import tech.nodeforia.server.dao.dashboard.DashboardService;
import tech.nodeforia.server.dao.queue.QueueService;
import tech.nodeforia.server.dao.rule.RuleChainService;
import tech.nodeforia.server.dao.tenant.TenantService;

import java.util.UUID;

import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = AssetProfileDataValidator.class)
class AssetProfileDataValidatorTest {

    @MockitoBean
    AssetProfileDao assetProfileDao;
    @MockitoBean
    AssetProfileService assetProfileService;
    @MockitoBean
    TenantService tenantService;
    @MockitoBean
    QueueService queueService;
    @MockitoBean
    RuleChainService ruleChainService;
    @MockitoBean
    DashboardService dashboardService;
    @MockitoSpyBean
    AssetProfileDataValidator validator;
    TenantId tenantId = TenantId.fromUUID(UUID.fromString("9ef79cdf-37a8-4119-b682-2e7ed4e018da"));

    @BeforeEach
    void setUp() {
        willReturn(true).given(tenantService).tenantExists(tenantId);
    }

    @Test
    void testValidateNameInvocation() {
        AssetProfile assetProfile = new AssetProfile();
        assetProfile.setName("prod");
        assetProfile.setTenantId(tenantId);

        validator.validateDataImpl(tenantId, assetProfile);
        verify(validator).validateString("Asset profile name", assetProfile.getName());
    }

}