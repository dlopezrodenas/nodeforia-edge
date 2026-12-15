// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.install;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.info.BuildProperties;

import java.util.Optional;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectInfoTest {

    @Test
    void distributionVersionDoesNotChangeTheDatabaseSchemaVersion() {
        Properties properties = new Properties();
        properties.setProperty("version", "0.0.1");
        ProjectInfo projectInfo = new ProjectInfo(Optional.of(new BuildProperties(properties)));

        assertThat(projectInfo.getProjectVersion()).isEqualTo("0.0.1");
        assertThat(new DefaultDatabaseSchemaSettingsService(projectInfo, null).getPackageSchemaVersion())
                .isEqualTo("4.3.1.9");
    }

    @ParameterizedTest
    @CsvSource({
            "4.2.2, 4.2.2",
            "4.2.2-SNAPSHOT, 4.2.2",
            "4.2.2PE-SNAPSHOT, 4.2.2",
            "4.2.2.8PE, 4.2.2.8",
            "4.2.2PAAS.cbeee8ba6f2, 4.2.2",
            "4.2.2-RC1, 4.2.2"
    })
    void keepsOnlyTheLeadingNumericVersion(String buildVersion, String expected) {
        Properties properties = new Properties();
        properties.setProperty("version", buildVersion);

        assertThat(new ProjectInfo(Optional.of(new BuildProperties(properties))).getProjectVersion()).isEqualTo(expected);
    }

}
