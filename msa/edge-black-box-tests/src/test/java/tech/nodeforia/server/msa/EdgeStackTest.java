// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.msa;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EdgeStackTest {
    @Test
    void validateProfilesAndIsolation() throws Exception {
        run("python3", "-B", "-m", "unittest", "-v", "test_stack");
    }

    static void run(String... command) throws Exception {
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        try (var reader = process.inputReader(StandardCharsets.UTF_8)) {
            reader.lines().forEach(System.out::println);
        }
        assertEquals(0, process.waitFor(), "See captured output in the Surefire report");
    }
}
