/**
 * SPDX-FileCopyrightText: Copyright The Thingsboard Authors
 * SPDX-FileCopyrightText: Copyright The NodeForIA Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package tech.nodeforia.server.msa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EdgeStackTest {
    @Test
    void validateProfilesAndIsolation() throws Exception {
        assertEquals(0, new ProcessBuilder("python3", "-B", "-m", "unittest", "-v", "test_stack")
                .inheritIO().start().waitFor());
    }
}
