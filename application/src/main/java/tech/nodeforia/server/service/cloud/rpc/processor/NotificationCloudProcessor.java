// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.NotificationRuleId;
import tech.nodeforia.server.common.data.id.NotificationTargetId;
import tech.nodeforia.server.common.data.id.NotificationTemplateId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.rule.NotificationRule;
import tech.nodeforia.server.common.data.notification.targets.NotificationTarget;
import tech.nodeforia.server.common.data.notification.template.NotificationTemplate;
import tech.nodeforia.server.dao.notification.NotificationRuleService;
import tech.nodeforia.server.dao.notification.NotificationTargetService;
import tech.nodeforia.server.dao.notification.NotificationTemplateService;
import tech.nodeforia.server.gen.edge.v1.NotificationRuleUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.NotificationTargetUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.NotificationTemplateUpdateMsg;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@TbCoreComponent
public class NotificationCloudProcessor extends BaseEdgeProcessor {

    public ListenableFuture<Void> processNotificationRuleMsgFromCloud(TenantId tenantId, NotificationRuleUpdateMsg notificationRuleUpdateMsg) {
        switch (notificationRuleUpdateMsg.getMsgType()) {
            case ENTITY_CREATED_RPC_MESSAGE:
            case ENTITY_UPDATED_RPC_MESSAGE:
                NotificationRule notificationRule = JacksonUtil.fromString(notificationRuleUpdateMsg.getEntity(), NotificationRule.class, true);
                if (notificationRule == null) {
                    throw new RuntimeException("[{" + tenantId + "}] notificationRuleUpdateMsg {" + notificationRuleUpdateMsg + "} cannot be converted to notification rule");
                }
                NotificationRuleService notificationRuleService = edgeCtx.getNotificationRuleService();
                Optional<NotificationRule> edgeNotificationRule = notificationRuleService.findNotificationRuleByTenantIdAndName(tenantId, notificationRule.getName());
                edgeNotificationRule.filter(rule -> !rule.getId().equals(notificationRule.getId()))
                        .ifPresent(rule -> notificationRuleService.deleteNotificationRuleById(tenantId, rule.getId()));

                notificationRuleService.saveNotificationRule(tenantId, notificationRule);
                return Futures.immediateFuture(null);
            case ENTITY_DELETED_RPC_MESSAGE:
                NotificationRuleId notificationRuleId = new NotificationRuleId(new UUID(notificationRuleUpdateMsg.getIdMSB(), notificationRuleUpdateMsg.getIdLSB()));
                NotificationRule notificationRuleToDelete = edgeCtx.getNotificationRuleService().findNotificationRuleById(tenantId, notificationRuleId);
                if (notificationRuleToDelete != null) {
                    edgeCtx.getNotificationRuleService().deleteNotificationRuleById(tenantId, notificationRuleId);
                }
                return Futures.immediateFuture(null);
            default:
                return handleUnsupportedMsgType(notificationRuleUpdateMsg.getMsgType());
        }
    }

    public ListenableFuture<Void> processNotificationTargetMsgFromCloud(TenantId tenantId, NotificationTargetUpdateMsg notificationTargetUpdateMsg) {
        switch (notificationTargetUpdateMsg.getMsgType()) {
            case ENTITY_CREATED_RPC_MESSAGE:
            case ENTITY_UPDATED_RPC_MESSAGE:
                NotificationTarget notificationTarget = JacksonUtil.fromString(notificationTargetUpdateMsg.getEntity(), NotificationTarget.class, true);
                if (notificationTarget == null) {
                    throw new RuntimeException("[{" + tenantId + "}] notificationTargetUpdateMsg {" + notificationTargetUpdateMsg + "} cannot be converted to notification target");
                }
                NotificationTargetService notificationTargetService = edgeCtx.getNotificationTargetService();
                Optional<NotificationTarget> edgeNotificationTarget = notificationTargetService.findNotificationTargetByTenantIdAndName(tenantId, notificationTarget.getName());
                edgeNotificationTarget.filter(target -> !target.getId().equals(notificationTarget.getId()))
                        .ifPresent(target -> notificationTargetService.deleteNotificationTargetById(tenantId, target.getId()));

                notificationTargetService.saveNotificationTarget(tenantId, notificationTarget);
                return Futures.immediateFuture(null);
            case ENTITY_DELETED_RPC_MESSAGE:
                NotificationTargetId notificationTargetId = new NotificationTargetId(new UUID(notificationTargetUpdateMsg.getIdMSB(), notificationTargetUpdateMsg.getIdLSB()));
                NotificationTarget notificationTargetToDelete = edgeCtx.getNotificationTargetService().findNotificationTargetById(tenantId, notificationTargetId);
                if (notificationTargetToDelete != null) {
                    edgeCtx.getNotificationTargetService().deleteNotificationTargetById(tenantId, notificationTargetId);
                }
                return Futures.immediateFuture(null);
            default:
                return handleUnsupportedMsgType(notificationTargetUpdateMsg.getMsgType());
        }
    }

    public ListenableFuture<Void> processNotificationTemplateMsgFromCloud(TenantId tenantId, NotificationTemplateUpdateMsg notificationTemplateUpdateMsg) {
        switch (notificationTemplateUpdateMsg.getMsgType()) {
            case ENTITY_CREATED_RPC_MESSAGE:
            case ENTITY_UPDATED_RPC_MESSAGE:
                NotificationTemplate notificationTemplate = JacksonUtil.fromString(notificationTemplateUpdateMsg.getEntity(), NotificationTemplate.class, true);
                if (notificationTemplate == null) {
                    throw new RuntimeException("[{" + tenantId + "}] notificationTemplateUpdateMsg {" + notificationTemplateUpdateMsg + "} cannot be converted to notification template");
                }
                NotificationTemplateService notificationTemplateService = edgeCtx.getNotificationTemplateService();
                Optional<NotificationTemplate> edgeNotificationTemplate = notificationTemplateService.findNotificationTemplateByTenantIdAndName(tenantId, notificationTemplate.getName());
                edgeNotificationTemplate.filter(template -> !template.getId().equals(notificationTemplate.getId()))
                        .ifPresent(template -> notificationTemplateService.deleteNotificationTemplateById(tenantId, template.getId()));

                notificationTemplateService.saveNotificationTemplate(tenantId, notificationTemplate);
                return Futures.immediateFuture(null);
            case ENTITY_DELETED_RPC_MESSAGE:
                NotificationTemplateId notificationTemplateId = new NotificationTemplateId(new UUID(notificationTemplateUpdateMsg.getIdMSB(), notificationTemplateUpdateMsg.getIdLSB()));
                NotificationTemplate notificationTemplateToDelete = edgeCtx.getNotificationTemplateService().findNotificationTemplateById(tenantId, notificationTemplateId);
                if (notificationTemplateToDelete != null) {
                    edgeCtx.getNotificationTemplateService().deleteNotificationTemplateById(tenantId, notificationTemplateId);
                }
                return Futures.immediateFuture(null);
            default:
                return handleUnsupportedMsgType(notificationTemplateUpdateMsg.getMsgType());
        }
    }

}
