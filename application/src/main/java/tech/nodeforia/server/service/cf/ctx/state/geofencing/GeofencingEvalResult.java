// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf.ctx.state.geofencing;

import jakarta.annotation.Nullable;
import tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingPresenceStatus;
import tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingTransitionEvent;

public record GeofencingEvalResult(@Nullable GeofencingTransitionEvent transition,
                                   GeofencingPresenceStatus status) {
}
