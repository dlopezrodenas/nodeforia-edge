// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import static org.assertj.core.api.Assertions.assertThat;

@DaoSqlTest
@TestPropertySource(properties = {"spring.config.name=tb-edge", "ui.branding.config-file="})
public class UiSettingsDefaultControllerTest extends AbstractControllerTest {

    @Test
    public void returnsNodeForIaBrandingWhenOnlyTheEdgeConfigIsLoaded() throws Exception {
        resetTokens();
        JsonNode response = doGet("/api/noauth/uiSettings/branding", JsonNode.class);

        assertThat(response.path("platformName").asText()).isEqualTo("NodeForIA");
        assertThat(response.path("htmlTitle").asText()).isEqualTo("NodeForIA");
        assertThat(response.path("assets").path("logoMain").asText()).isEqualTo("assets/nodeforia-mark.svg");
    }
}
