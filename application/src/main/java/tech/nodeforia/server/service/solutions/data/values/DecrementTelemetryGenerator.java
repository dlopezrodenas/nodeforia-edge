// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.values;

import com.fasterxml.jackson.databind.node.ObjectNode;
import tech.nodeforia.server.service.solutions.data.definition.TelemetryProfile;

import static tech.nodeforia.server.service.solutions.data.values.GeneratorTools.randomDouble;

public class DecrementTelemetryGenerator extends IncDecTelemetryGenerator<DecrementValueStrategyDefinition> {

    public DecrementTelemetryGenerator(TelemetryProfile telemetryProfile) {
        super(telemetryProfile);
    }

    @Override
    public void addValue(long ts, ObjectNode values) {
        double step = randomDouble(strategy.getMinDecrement(), strategy.getMaxDecrement());
        double newValue = value - step;
        value = Math.max(newValue, endValue);
        put(values, value);
    }

}
