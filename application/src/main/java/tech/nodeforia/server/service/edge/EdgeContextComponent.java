// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.cache.limits.RateLimitService;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.msg.notification.NotificationRuleProcessor;
import tech.nodeforia.server.dao.ai.AiModelService;
import tech.nodeforia.server.dao.pat.ApiKeyService;
import tech.nodeforia.server.dao.alarm.AlarmCommentService;
import tech.nodeforia.server.dao.alarm.AlarmService;
import tech.nodeforia.server.dao.asset.AssetProfileService;
import tech.nodeforia.server.dao.asset.AssetService;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.cf.CalculatedFieldService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.dashboard.DashboardService;
import tech.nodeforia.server.dao.device.DeviceCredentialsService;
import tech.nodeforia.server.dao.device.DeviceProfileService;
import tech.nodeforia.server.dao.device.DeviceService;
import tech.nodeforia.server.dao.domain.DomainService;
import tech.nodeforia.server.dao.edge.EdgeEventService;
import tech.nodeforia.server.dao.edge.EdgeService;
import tech.nodeforia.server.dao.edge.stats.EdgeStatsCounterService;
import tech.nodeforia.server.dao.entityview.EntityViewService;
import tech.nodeforia.server.dao.notification.NotificationRuleService;
import tech.nodeforia.server.dao.notification.NotificationTargetService;
import tech.nodeforia.server.dao.notification.NotificationTemplateService;
import tech.nodeforia.server.dao.oauth2.OAuth2ClientService;
import tech.nodeforia.server.dao.ota.OtaPackageService;
import tech.nodeforia.server.dao.queue.QueueService;
import tech.nodeforia.server.dao.relation.RelationService;
import tech.nodeforia.server.dao.resource.ResourceService;
import tech.nodeforia.server.dao.rule.RuleChainService;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.dao.settings.AdminSettingsService;
import tech.nodeforia.server.dao.tenant.TbTenantProfileCache;
import tech.nodeforia.server.dao.tenant.TenantProfileService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.user.UserService;
import tech.nodeforia.server.dao.widget.WidgetTypeService;
import tech.nodeforia.server.dao.widget.WidgetsBundleService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.rpc.EdgeEventStorageSettings;
import tech.nodeforia.server.service.edge.rpc.EdgeRpcService;
import tech.nodeforia.server.service.rpc.TbRpcService;
import tech.nodeforia.server.service.edge.rpc.processor.EdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.ai.AiModelProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.apikey.ApiKeyProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.alarm.AlarmProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.alarm.comment.AlarmCommentProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.asset.AssetEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.asset.profile.AssetProfileEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.cf.CalculatedFieldProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.dashboard.DashboardEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.device.DeviceEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.device.profile.DeviceProfileEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.entityview.EntityViewEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.relation.RelationEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.resource.ResourceEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.rule.RuleChainEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.rule.RuleChainMetadataEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.section.SectionEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.telemetry.TelemetryEdgeProcessor;
import tech.nodeforia.server.service.edge.rpc.processor.user.UserProcessor;
import tech.nodeforia.server.service.edge.rpc.sync.EdgeRequestsService;
import tech.nodeforia.server.service.executors.GrpcCallbackExecutorService;
import tech.nodeforia.server.service.telemetry.TelemetrySubscriptionService;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Lazy
@Data
@Slf4j
@Component
@TbCoreComponent
public class EdgeContextComponent {

    private final Map<EdgeEventType, EdgeProcessor> processorMap = new EnumMap<>(EdgeEventType.class);

    @Autowired
    public EdgeContextComponent(List<EdgeProcessor> processors) {
        processors.forEach(processor -> {
            EdgeEventType eventType = processor.getEdgeEventType();
            if (eventType != null) {
                processorMap.put(eventType, processor);
            }
        });
    }

    // services
    @Autowired
    private TelemetrySubscriptionService tsSubService;

    @Autowired
    private AdminSettingsService adminSettingsService;

    @Autowired
    private AlarmCommentService alarmCommentService;

    @Autowired
    private AlarmService alarmService;

    @Autowired
    private AssetProfileService assetProfileService;

    @Autowired
    private AssetService assetService;

    @Autowired
    private AttributesService attributesService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private DeviceCredentialsService deviceCredentialsService;

    @Autowired
    private DeviceProfileService deviceProfileService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private TbRpcService tbRpcService;

    @Autowired
    private DomainService domainService;

    @Autowired
    private EdgeEventService edgeEventService;

    @Autowired
    private EdgeRequestsService edgeRequestsService;

    @Autowired(required = false)
    private EdgeRpcService edgeRpcService;

    @Autowired
    private EdgeService edgeService;

    @Autowired
    private EntityViewService entityViewService;

    @Autowired
    private NotificationRuleService notificationRuleService;

    @Autowired
    private NotificationTargetService notificationTargetService;

    @Autowired
    private NotificationTemplateService notificationTemplateService;

    @Autowired
    private OAuth2ClientService oAuth2ClientService;

    @Autowired
    private OtaPackageService otaPackageService;

    @Autowired
    private QueueService queueService;

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private RelationService relationService;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private RuleChainService ruleChainService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private TbClusterService clusterService;

    @Autowired
    private TenantProfileService tenantProfileService;

    @Autowired
    private TbTenantProfileCache tenantProfileCache;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private UserService userService;

    @Autowired
    private WidgetTypeService widgetTypeService;

    @Autowired
    private WidgetsBundleService widgetsBundleService;

    @Autowired
    private Optional<EdgeStatsCounterService> statsCounterService;

    // processors
    @Autowired
    private AlarmProcessor alarmProcessor;

    @Autowired
    private AlarmCommentProcessor alarmCommentProcessor;

    @Autowired
    private AssetEdgeProcessor assetProcessor;

    @Autowired
    private AssetProfileEdgeProcessor assetProfileProcessor;

    @Autowired
    private DashboardEdgeProcessor dashboardProcessor;

    @Autowired
    private DeviceEdgeProcessor deviceProcessor;

    @Autowired
    private DeviceProfileEdgeProcessor deviceProfileProcessor;

    @Autowired
    private EntityViewEdgeProcessor entityViewProcessor;

    @Autowired
    private NotificationRuleProcessor ruleProcessor;

    @Autowired
    private RelationEdgeProcessor relationProcessor;

    @Autowired
    private ResourceEdgeProcessor resourceProcessor;

    @Autowired
    private RuleChainEdgeProcessor ruleChainProcessor;

    @Autowired
    private RuleChainMetadataEdgeProcessor ruleChainMetadataProcessor;

    @Autowired
    private TelemetryEdgeProcessor telemetryProcessor;

    // config
    @Autowired
    private EdgeEventStorageSettings edgeEventStorageSettings;

    // callback
    @Autowired
    private GrpcCallbackExecutorService grpcCallbackExecutorService;

    @Autowired
    private CalculatedFieldService calculatedFieldService;

    @Autowired
    private CalculatedFieldProcessor calculatedFieldProcessor;

    @Autowired
    private AiModelService aiModelService;

    @Autowired
    private AiModelProcessor aiModelProcessor;

    @Autowired
    private ApiKeyService apiKeyService;

    @Autowired
    private ApiKeyProcessor apiKeyProcessor;

    @Autowired
    private UserProcessor userProcessor;

    @Autowired
    private SectionEdgeProcessor sectionProcessor;

    public EdgeProcessor getProcessor(EdgeEventType edgeEventType) {
        EdgeProcessor processor = processorMap.get(edgeEventType);
        if (processor == null) {
            throw new UnsupportedOperationException("No processor found for EdgeEventType: " + edgeEventType);
        }
        return processor;
    }

}
