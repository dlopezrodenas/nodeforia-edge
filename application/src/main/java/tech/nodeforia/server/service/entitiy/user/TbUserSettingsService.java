// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.user;

import com.fasterxml.jackson.databind.JsonNode;
import tech.nodeforia.server.common.data.id.DashboardId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.settings.UserDashboardAction;
import tech.nodeforia.server.common.data.settings.UserDashboardsInfo;
import tech.nodeforia.server.common.data.settings.UserSettings;
import tech.nodeforia.server.common.data.settings.UserSettingsType;

import java.util.List;

public interface TbUserSettingsService {

    void updateUserSettings(TenantId tenantId, UserId userId, UserSettingsType type, JsonNode settings);

    UserSettings saveUserSettings(TenantId tenantId, UserSettings userSettings);

    UserSettings findUserSettings(TenantId tenantId, UserId userId, UserSettingsType type);

    void deleteUserSettings(TenantId tenantId, UserId userId, UserSettingsType type, List<String> jsonPaths);

    UserDashboardsInfo findUserDashboardsInfo(TenantId tenantId, UserId id);

    UserDashboardsInfo reportUserDashboardAction(TenantId tenantId, UserId id, DashboardId dashboardId, UserDashboardAction action);
}
