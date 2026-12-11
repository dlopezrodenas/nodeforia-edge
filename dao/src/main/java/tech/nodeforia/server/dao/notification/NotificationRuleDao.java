// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.notification;

import tech.nodeforia.server.common.data.id.NotificationRuleId;
import tech.nodeforia.server.common.data.id.NotificationTargetId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.rule.NotificationRule;
import tech.nodeforia.server.common.data.notification.rule.NotificationRuleInfo;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerType;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.Dao;
import tech.nodeforia.server.dao.ExportableEntityDao;

import java.util.List;

public interface NotificationRuleDao extends Dao<NotificationRule>, ExportableEntityDao<NotificationRuleId, NotificationRule> {

    PageData<NotificationRule> findByTenantIdAndPageLink(TenantId tenantId, PageLink pageLink);

    PageData<NotificationRuleInfo> findInfosByTenantIdAndPageLink(TenantId tenantId, PageLink pageLink);

    boolean existsByTenantIdAndTargetId(TenantId tenantId, NotificationTargetId targetId);

    List<NotificationRule> findByTenantIdAndTriggerTypeAndEnabled(TenantId tenantId, NotificationRuleTriggerType triggerType, boolean enabled);

    NotificationRuleInfo findInfoById(TenantId tenantId, NotificationRuleId id);

    void removeByTenantId(TenantId tenantId);

}
