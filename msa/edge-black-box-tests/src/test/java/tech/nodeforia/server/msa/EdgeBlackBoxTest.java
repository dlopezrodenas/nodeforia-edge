// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.msa;

import org.junit.jupiter.api.Test;

class EdgeBlackBoxTest {
    @Test
    void verifyEdgeThroughProxy() throws Exception {
        EdgeStackTest.run("python3", "-B", "acceptance.py", System.getProperty("database"));
    }
}
