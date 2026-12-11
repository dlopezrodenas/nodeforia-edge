// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.emulator;

import com.fasterxml.jackson.databind.node.ObjectNode;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.service.solutions.data.definition.EmulatorDefinition;
import tech.nodeforia.server.service.solutions.data.values.TelemetryGenerator;
import tech.nodeforia.server.service.solutions.data.values.TelemetryGeneratorFactory;

import java.util.HashMap;
import java.util.Map;

public class BasicEmulator implements SimpleEmulator {

    private final Map<String, TelemetryGenerator> tsGenerators = new HashMap<>();

    @Override
    public void init(EmulatorDefinition emulatorDefinition) {
        emulatorDefinition.getTelemetryProfiles().forEach(tp -> tsGenerators.put(tp.getKey(), TelemetryGeneratorFactory.create(tp)));
    }

    @Override
    public ObjectNode getValue(long ts) {
        ObjectNode values = JacksonUtil.newObjectNode();
        tsGenerators.values().forEach(gen -> gen.addValue(ts, values));
        return values;
    }
}
