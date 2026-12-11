// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.edge.rpc;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PackageIdentityTest {

    @Test
    void edgeApiClassesLiveInTheNodeForiaPackage() {
        assertThat(EdgeVersionComparator.class.getPackageName()).isEqualTo("tech.nodeforia.edge.rpc");
    }
}
