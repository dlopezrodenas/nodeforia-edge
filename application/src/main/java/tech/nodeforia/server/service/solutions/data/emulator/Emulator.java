// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.emulator;

import tech.nodeforia.server.service.solutions.data.definition.EmulatorDefinition;

public interface Emulator {

    void init(EmulatorDefinition emulatorDefinition);

}
