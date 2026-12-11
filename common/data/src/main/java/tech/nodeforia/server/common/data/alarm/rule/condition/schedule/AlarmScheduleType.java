// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.alarm.rule.condition.schedule;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema
public enum AlarmScheduleType {
    ANY_TIME,
    SPECIFIC_TIME,
    CUSTOM
}
