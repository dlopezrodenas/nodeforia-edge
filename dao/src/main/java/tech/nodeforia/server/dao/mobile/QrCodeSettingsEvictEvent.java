// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.mobile;

import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;

@Data
public class QrCodeSettingsEvictEvent {
    private final TenantId tenantId;
}
