// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.telemetry.cmd.v2;

import lombok.Data;
import tech.nodeforia.server.common.data.kv.Aggregation;

@Data
public class AggKey {

    private int id;
    private String key;
    private Aggregation agg;

    private Long previousStartTs;
    private Long previousEndTs;
    private Boolean previousValueOnly;

}
