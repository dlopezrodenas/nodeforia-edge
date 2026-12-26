// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.section.SectionAssignmentService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.usagerecord.ApiLimitService;
import tech.nodeforia.server.exception.EntitiesLimitExceededException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = DashboardDataValidator.class)
class DashboardDataValidatorTest {

    @MockitoBean
    TenantService tenantService;
    @MockitoBean
    ApiLimitService apiLimitService;
    @MockitoBean
    SectionAssignmentService sectionAssignmentService;
    @MockitoSpyBean
    DashboardDataValidator validator;
    TenantId tenantId = TenantId.fromUUID(UUID.fromString("9ef79cdf-37a8-4119-b682-2e7ed4e018da"));

    @BeforeEach
    void setUp() {
        willReturn(true).given(tenantService).tenantExists(tenantId);
    }

    @Test
    void testValidateNameInvocation() {
        Dashboard dashboard = new Dashboard();
        dashboard.setTitle("flight control");
        dashboard.setTenantId(tenantId);

        validator.validateDataImpl(tenantId, dashboard);
        verify(validator).validateString("Dashboard title", dashboard.getTitle());
    }

    @Test
    void validateMaxDashboardsPerTenant_doesNotThrow_whenLimitNotReached() {
        willReturn(true).given(apiLimitService).checkEntitiesLimit(tenantId, EntityType.DASHBOARD);

        assertThatNoException().isThrownBy(() -> validator.validateMaxDashboardsPerTenant(tenantId));
    }

    @Test
    void validateMaxDashboardsPerTenant_throwsEntitiesLimitExceeded_whenLimitReached() {
        long limit = 5;
        willReturn(false).given(apiLimitService).checkEntitiesLimit(tenantId, EntityType.DASHBOARD);
        willReturn(limit).given(apiLimitService).getLimit(eq(tenantId), any());

        assertThatThrownBy(() -> validator.validateMaxDashboardsPerTenant(tenantId))
                .isInstanceOfSatisfying(EntitiesLimitExceededException.class, ex -> {
                    assertThat(ex.getTenantId()).isEqualTo(tenantId);
                    assertThat(ex.getEntityType()).isEqualTo(EntityType.DASHBOARD);
                    assertThat(ex.getLimit()).isEqualTo(limit);
                });
    }

}
