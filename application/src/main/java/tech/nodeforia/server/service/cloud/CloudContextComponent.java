// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.dao.cloud.EdgeSettingsService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.cloud.rpc.CloudEventStorageSettings;
import tech.nodeforia.server.service.cloud.rpc.processor.AdminSettingsCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.AiModelCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.AlarmCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.AlarmCommentCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.ApiKeyCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.AssetCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.AssetProfileCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.CalculatedFieldCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.CustomerCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.DashboardCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.DeviceCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.DeviceProfileCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.EdgeCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.EntityViewCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.MailCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.NotificationCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.OAuth2CloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.SendNotificationCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.SmsCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.OtaPackageCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.QueueCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.RelationCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.ResourceCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.RuleChainCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.SectionCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.TelemetryCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.TenantCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.TenantProfileCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.UserCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.WidgetBundleCloudProcessor;
import tech.nodeforia.server.service.cloud.rpc.processor.WidgetTypeCloudProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.EdgeProcessor;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Lazy
@Data
@Slf4j
@Component
@TbCoreComponent
public class CloudContextComponent {

    private Map<CloudEventType, EdgeProcessor> processorMap = new EnumMap<>(CloudEventType.class);

    @Autowired
    public CloudContextComponent(List<EdgeProcessor> processors) {
        processors.forEach(processor -> {
            CloudEventType eventType = processor.getCloudEventType();
            if (eventType != null) {
                processorMap.put(eventType, processor);
            }
        });
    }

    // services
    @Autowired
    private AttributesService attributesService;

    @Autowired
    private CloudEventService cloudEventService;

    // processors
    @Autowired
    private AdminSettingsCloudProcessor adminSettingsProcessor;

    @Autowired
    private AlarmCommentCloudProcessor alarmCommentProcessor;

    @Autowired
    private AlarmCloudProcessor alarmProcessor;

    @Autowired
    private AssetCloudProcessor assetProcessor;

    @Autowired
    private AssetProfileCloudProcessor assetProfileProcessor;

    @Autowired
    private CustomerCloudProcessor customerProcessor;

    @Autowired
    private DashboardCloudProcessor dashboardProcessor;

    @Autowired
    private DeviceCloudProcessor deviceProcessor;

    @Autowired
    private DeviceProfileCloudProcessor deviceProfileProcessor;

    @Autowired
    private EdgeCloudProcessor edgeProcessor;

    @Autowired
    private EntityViewCloudProcessor entityViewProcessor;

    @Autowired
    private NotificationCloudProcessor notificationProcessor;

    @Autowired
    private OAuth2CloudProcessor oAuth2Processor;

    @Autowired
    private OtaPackageCloudProcessor otaPackageProcessor;

    @Autowired
    private QueueCloudProcessor queueProcessor;

    @Autowired
    private RelationCloudProcessor relationProcessor;

    @Autowired
    private ResourceCloudProcessor resourceProcessor;

    @Autowired
    private RuleChainCloudProcessor ruleChainProcessor;

    @Autowired
    private TelemetryCloudProcessor telemetryProcessor;

    @Autowired
    private TenantCloudProcessor tenantProcessor;

    @Autowired
    private TenantProfileCloudProcessor tenantProfileProcessor;

    @Autowired
    private UserCloudProcessor userProcessor;

    @Autowired
    private WidgetBundleCloudProcessor widgetsBundleProcessor;

    @Autowired
    private WidgetTypeCloudProcessor widgetTypeProcessor;

    // config
    @Autowired
    private EdgeSettingsService edgeSettingsService;

    @Autowired
    private CloudEventStorageSettings cloudEventStorageSettings;

    @Autowired
    private CalculatedFieldCloudProcessor calculatedFieldProcessor;

    @Autowired
    private AiModelCloudProcessor aiModelProcessor;

    @Autowired
    private MailCloudProcessor mailProcessor;

    @Autowired
    private SmsCloudProcessor smsProcessor;

    @Autowired
    private SendNotificationCloudProcessor sendNotificationProcessor;

    @Autowired
    private ApiKeyCloudProcessor apiKeyCloudProcessor;

    @Autowired
    private SectionCloudProcessor sectionProcessor;

    // callback
    @Autowired
    private DbCallbackExecutorService dbCallbackExecutorService;

    public EdgeProcessor getProcessor(CloudEventType cloudEventType) {
        EdgeProcessor processor = processorMap.get(cloudEventType);
        if (processor == null) {
            throw new UnsupportedOperationException("No processor found for CloudEventType: " + cloudEventType);
        }
        return processor;
    }

}
