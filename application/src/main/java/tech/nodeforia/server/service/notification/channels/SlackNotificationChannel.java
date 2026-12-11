// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.notification.channels;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.NotificationDeliveryMethod;
import tech.nodeforia.server.common.data.notification.targets.slack.SlackConversation;
import tech.nodeforia.server.common.data.notification.template.SlackDeliveryMethodNotificationTemplate;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.service.notification.EdgeNotificationRequest;
import tech.nodeforia.server.service.notification.NotificationProcessingContext;

/**
 * On the Edge the Slack channel is a thin client. The Slack bot token lives only on the Cloud (in the
 * {@code notifications} admin settings that no longer sync to the Edge), so the Edge packages the send into
 * an {@link EdgeNotificationRequest} and enqueues a SEND_NOTIFICATION cloud event; the Cloud resolves the
 * token and posts to Slack.
 */
@Component
@RequiredArgsConstructor
public class SlackNotificationChannel implements NotificationChannel<SlackConversation, SlackDeliveryMethodNotificationTemplate> {

    private final CloudEventService cloudEventService;

    @Override
    public void sendNotification(SlackConversation conversation, SlackDeliveryMethodNotificationTemplate processedTemplate, NotificationProcessingContext ctx) throws Exception {
        EdgeNotificationRequest request = EdgeNotificationRequest.builder()
                .method(EdgeNotificationRequest.NotificationMethod.SEND_SLACK)
                .conversationId(conversation.getId())
                .message(processedTemplate.getBody())
                .build();

        cloudEventService.saveCloudEvent(ctx.getTenantId(), CloudEventType.TENANT, EdgeEventActionType.SEND_NOTIFICATION,
                ctx.getTenantId(), JacksonUtil.valueToTree(request));
    }

    @Override
    public void check(TenantId tenantId) throws Exception {
        // Slack config lives on the Cloud; the Edge delegates the send, so nothing to verify locally.
    }

    @Override
    public NotificationDeliveryMethod getDeliveryMethod() {
        return NotificationDeliveryMethod.SLACK;
    }

}
