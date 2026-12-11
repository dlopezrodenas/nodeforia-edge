// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.widget.WidgetTypeDetails;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.widget.WidgetTypeDao;
import tech.nodeforia.server.dao.widget.WidgetsBundleDao;

import java.util.UUID;

import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = WidgetTypeDataValidator.class)
class WidgetTypeDataValidatorTest {
    @MockitoBean
    WidgetTypeDao widgetTypeDao;
    @MockitoBean
    WidgetsBundleDao widgetsBundleDao;
    @MockitoBean
    TenantService tenantService;
    @MockitoSpyBean
    WidgetTypeDataValidator validator;
    TenantId tenantId = TenantId.fromUUID(UUID.fromString("9ef79cdf-37a8-4119-b682-2e7ed4e018da"));

    @BeforeEach
    void setUp() {
        willReturn(true).given(tenantService).tenantExists(tenantId);
    }

    @Test
    void testValidateNameInvocation() {
        WidgetTypeDetails widgetTypeDetails = new WidgetTypeDetails();
        widgetTypeDetails.setName("widget type gas");
        widgetTypeDetails.setDescriptor(JacksonUtil.toJsonNode("{\"content\":\"empty\"}"));
        widgetTypeDetails.setTenantId(tenantId);

        validator.validateDataImpl(tenantId, widgetTypeDetails);
        verify(validator).validateString("Widgets type name", widgetTypeDetails.getName());
    }

}
