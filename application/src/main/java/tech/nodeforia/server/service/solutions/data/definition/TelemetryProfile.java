// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.definition;

import lombok.AllArgsConstructor;
import lombok.Data;
import tech.nodeforia.server.service.solutions.data.values.ValueStrategyDefinition;

@Data
@AllArgsConstructor
public class TelemetryProfile {

    private String key;
    private ValueStrategyDefinition valueStrategy;

}
