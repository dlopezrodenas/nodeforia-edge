// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.user;

import lombok.Data;
import tech.nodeforia.server.common.data.settings.UserSettingsCompositeKey;

@Data
public class UserSettingsEvictEvent {
    private final UserSettingsCompositeKey key;
}
