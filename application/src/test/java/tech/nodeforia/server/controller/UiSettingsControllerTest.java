// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import java.io.IOException;
import java.nio.file.Files;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DaoSqlTest
@TestPropertySource(properties = "spring.config.location=classpath:/tb-edge.yml")
public class UiSettingsControllerTest extends AbstractControllerTest {

    @ClassRule
    public static final TemporaryFolder CONFIG = new TemporaryFolder();

    @BeforeClass
    public static void writeOperatorConfig() throws IOException {
        Files.writeString(CONFIG.getRoot().toPath().resolve("nodeforia.yml"), """
                spring:
                  datasource:
                    url: 'invalid-test-datasource'
                ui:
                  help:
                    base-url: /must-not-override-help
                  branding:
                    platform-name: Test Edge
                    html-title: ' '
                    tenant-id: ignored-tenant
                    secret: ignored-secret
                    assets:
                      logo-main: /assets/operator.svg
                      favicon: 'javascript:bad()'
                    colors:
                      primary: '#123456'
                    external-urls:
                      documentation: https://example.test/docs
                """);
    }

    @DynamicPropertySource
    static void brandingFile(DynamicPropertyRegistry registry) {
        registry.add("ui.branding.config-file", () -> CONFIG.getRoot().toPath().resolve("nodeforia.yml").toString());
    }

    @Test
    public void returnsOnlyPublicBrandingWithPerFieldFallbacks() throws Exception {
        resetTokens();
        JsonNode response = doGet("/api/noauth/uiSettings/branding", JsonNode.class);

        assertThat(response).isEqualTo(JacksonUtil.toJsonNode("""
                {
                  "platformName": "Test Edge",
                  "htmlTitle": "NodeForIA",
                  "assets": {
                    "logoMain": "/assets/operator.svg",
                    "logoLight": "assets/nodeforia-mark.svg",
                    "logoDark": "assets/nodeforia-mark.svg",
                    "iconSmall": "assets/nodeforia-mark.svg",
                    "favicon": "assets/nodeforia-mark.svg",
                    "symbolIcon": "mdi:cube-outline",
                    "loginBackground": "",
                    "appBackground": ""
                  },
                  "colors": {
                    "primary": "#123456", "secondary": "#00D084", "accent": "#C7F000",
                    "background": "#0B1F1C", "text": "#E5E7EB", "sidebar": "#00594F",
                    "header": "#00594F", "button": "#00D084"
                  },
                  "externalUrls": {
                    "mainWeb": "https://nodeforia.tech", "documentation": "https://example.test/docs",
                    "support": "https://nodeforia.tech/support", "corporate": "https://nodeforia.tech", "github": ""
                  }
                }
                """));
        loginTenantAdmin();
        assertThat(doGet("/api/noauth/uiSettings/branding", JsonNode.class)).isEqualTo(response);
    }

    @Test
    public void helpSettingsRemainProtectedAndUseTheEdgeConfiguration() throws Exception {
        resetTokens();
        doGet("/api/uiSettings/helpBaseUrl").andExpect(status().isUnauthorized());
        loginTenantAdmin();
        doGet("/api/uiSettings/helpBaseUrl").andExpect(status().isOk())
                .andExpect(content().string("https://raw.githubusercontent.com/thingsboard/thingsboard-ui-help/release-4.3"));
    }
}
