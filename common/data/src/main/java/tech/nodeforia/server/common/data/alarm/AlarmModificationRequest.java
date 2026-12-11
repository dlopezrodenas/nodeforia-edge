// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.alarm;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;

public interface AlarmModificationRequest {

    TenantId getTenantId();

    AlarmSeverity getSeverity();

    long getStartTs();

    long getEndTs();

    void setStartTs(long startTs);

    void setEndTs(long endTs);

    UserId getUserId();
}
