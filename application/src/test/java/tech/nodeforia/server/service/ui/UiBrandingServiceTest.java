// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class UiBrandingServiceTest {

    @TempDir
    Path configDirectory;

    @Test
    void missingOperatorFileUsesNodeForIaDefaults() {
        var settings = new UiBrandingService(configDirectory.resolve("nodeforia.yml").toString()).getSettings();

        assertThat(settings.platformName()).isEqualTo("NodeForIA");
        assertThat(settings.assets().logoMain()).isEqualTo("assets/nodeforia-mark.svg");
    }

    @Test
    void malformedOperatorFileDoesNotPreventUsingDefaults() throws IOException {
        Path config = Files.writeString(configDirectory.resolve("nodeforia.yml"), "ui: [");

        assertThat(new UiBrandingService(config.toString()).getSettings())
                .isEqualTo(new UiBrandingService("").getSettings());
    }

    @Test
    void invalidOverridesAreIgnoredIndependentlyAndPlaceholdersAreNeverExpanded() throws IOException {
        Path config = Files.writeString(configDirectory.resolve("nodeforia.yml"), """
                ui:
                  branding:
                    platform-name: '${user.home}'
                    html-title: '  Operator title  '
                    assets:
                      logo-light: '//example.test/logo.svg'
                      login-background: https://example.test/background.png
                      symbol-icon: 'javascript:payload'
                    colors:
                      primary: 'not-a-color'
                    external-urls:
                      support: 'https://user:password@example.test'
                      github: https://example.test/source
                """);

        var settings = new UiBrandingService(config.toString()).getSettings();
        assertThat(settings.platformName()).isEqualTo("NodeForIA");
        assertThat(settings.htmlTitle()).isEqualTo("Operator title");
        assertThat(settings.assets().logoLight()).isEqualTo("assets/nodeforia-mark.svg");
        assertThat(settings.assets().loginBackground()).isEqualTo("https://example.test/background.png");
        assertThat(settings.assets().symbolIcon()).isEqualTo("mdi:cube-outline");
        assertThat(settings.colors().primary()).isEqualTo("#00594F");
        assertThat(settings.externalUrls().support()).isEqualTo("https://nodeforia.tech/support");
        assertThat(settings.externalUrls().github()).isEqualTo("https://example.test/source");
    }
}
