// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.install;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.RuleChainId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.rule.RuleChain;
import tech.nodeforia.server.common.data.rule.RuleChainMetaData;
import tech.nodeforia.server.dao.dashboard.DashboardService;
import tech.nodeforia.server.dao.oauth2.OAuth2ConfigTemplateService;
import tech.nodeforia.server.dao.resource.ImageService;
import tech.nodeforia.server.dao.resource.ResourceService;
import tech.nodeforia.server.dao.rule.RuleChainService;
import tech.nodeforia.server.dao.service.validator.RuleChainDataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.usagerecord.ApiLimitService;
import tech.nodeforia.server.dao.widget.WidgetTypeService;
import tech.nodeforia.server.dao.widget.WidgetsBundleService;
import tech.nodeforia.server.service.install.update.ResourcesUpdater;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willReturn;

@Slf4j
@SpringBootTest(classes = {InstallScripts.class, RuleChainDataValidator.class})
class InstallScriptsTest {

    @MockitoBean
    RuleChainService ruleChainService;
    @MockitoBean
    DashboardService dashboardService;
    @MockitoBean
    WidgetTypeService widgetTypeService;
    @MockitoBean
    WidgetsBundleService widgetsBundleService;
    @MockitoBean
    OAuth2ConfigTemplateService oAuth2TemplateService;
    @MockitoBean
    ResourceService resourceService;
    @MockitoBean
    ImageService imageService;
    @MockitoBean
    ResourcesUpdater resourcesUpdater;
    @MockitoSpyBean
    InstallScripts installScripts;

    @MockitoBean
    TenantService tenantService;
    @MockitoBean
    ApiLimitService apiLimitService;
    @MockitoSpyBean
    RuleChainDataValidator ruleChainValidator;
    TenantId tenantId = TenantId.fromUUID(UUID.fromString("9ef79cdf-37a8-4119-b682-2e7ed4e018da"));

    @BeforeEach
    void setUp() {
        willReturn(true).given(tenantService).tenantExists(tenantId);
        willReturn(true).given(apiLimitService).checkEntitiesLimit(any(), any());
    }

    @Test
    void testDefaultRuleChainsTemplates() {
        Path dir = installScripts.getTenantRuleChainsDir();
        installScripts.findRuleChainsFromPath(dir)
                .forEach(this::validateRuleChainTemplate);
    }

    @Test
    void testDefaultEdgeRuleChainsTemplates() {
        Path dir = installScripts.getEdgeRuleChainsDir();
        installScripts.findRuleChainsFromPath(dir)
                .forEach(this::validateRuleChainTemplate);
    }

    @Test
    void testDeviceProfileDefaultRuleChainTemplate() {
        validateRuleChainTemplate(installScripts.getDeviceProfileDefaultRuleChainTemplateFilePath());
    }

    private void validateRuleChainTemplate(Path templateFilePath) {
        log.warn("validateRuleChainTemplate {}", templateFilePath);
        JsonNode ruleChainJson = JacksonUtil.toJsonNode(templateFilePath.toFile());

        RuleChain ruleChain = JacksonUtil.treeToValue(ruleChainJson.get("ruleChain"), RuleChain.class);
        ruleChain.setTenantId(tenantId);
        ruleChainValidator.validate(ruleChain, RuleChain::getTenantId);
        ruleChain.setId(new RuleChainId(UUID.randomUUID()));

        RuleChainMetaData ruleChainMetaData = JacksonUtil.treeToValue(ruleChainJson.get("metadata"), RuleChainMetaData.class);
        ruleChainMetaData.setRuleChainId(ruleChain.getId());
        List<Throwable> throwables = RuleChainDataValidator.validateMetaData(ruleChainMetaData);

        assertThat(throwables).as("templateFilePath " + templateFilePath)
                .containsExactlyInAnyOrderElementsOf(Collections.emptyList());
    }

}
