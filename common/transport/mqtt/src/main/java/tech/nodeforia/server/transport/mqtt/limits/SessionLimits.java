// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.mqtt.limits;

import lombok.Data;
import tech.nodeforia.server.common.data.TransportPayloadType;

@Data
public class SessionLimits {

    private int maxPayloadSize;
    private int maxInflightMessages;
    private SessionRateLimits rateLimits;

    public record SessionRateLimits(String messages, String telemetryMessages, String telemetryDataPoints) {}
}
