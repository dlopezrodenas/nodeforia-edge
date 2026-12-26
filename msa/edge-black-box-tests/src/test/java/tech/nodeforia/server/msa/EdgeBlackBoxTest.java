/**
 * SPDX-FileCopyrightText: Copyright The Thingsboard Authors
 * SPDX-FileCopyrightText: Copyright The NodeForIA Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package tech.nodeforia.server.msa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EdgeBlackBoxTest {
    @Test
    void verifyEdgeThroughProxy() throws Exception {
        assertEquals(0, new ProcessBuilder("python3", "-B", "acceptance.py", System.getProperty("database"))
                .inheritIO().start().waitFor());
    }
}
