// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.common.util.SsrfProtectionValidator;
import tech.nodeforia.rule.engine.api.DeviceStateManager;
import tech.nodeforia.rule.engine.api.JobManager;
import tech.nodeforia.rule.engine.api.MailService;
import tech.nodeforia.rule.engine.api.MqttClientSettings;
import tech.nodeforia.rule.engine.api.TbHttpClientSettings;
import tech.nodeforia.rule.engine.api.NotificationCenter;
import tech.nodeforia.rule.engine.api.RuleEngineAiChatModelService;
import tech.nodeforia.rule.engine.api.SmsService;
import tech.nodeforia.rule.engine.api.notification.SlackService;
import tech.nodeforia.rule.engine.api.sms.SmsSenderFactory;
import tech.nodeforia.script.api.js.JsInvokeService;
import tech.nodeforia.script.api.tbel.TbelInvokeService;
import tech.nodeforia.server.actors.calculatedField.CalculatedFieldException;
import tech.nodeforia.server.actors.service.ActorService;
import tech.nodeforia.server.actors.tenant.DebugTbRateLimits;
import tech.nodeforia.server.cache.limits.RateLimitService;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.event.CalculatedFieldDebugEvent;
import tech.nodeforia.server.common.data.event.ErrorEvent;
import tech.nodeforia.server.common.data.event.LifecycleEvent;
import tech.nodeforia.server.common.data.event.RuleChainDebugEvent;
import tech.nodeforia.server.common.data.event.RuleNodeDebugEvent;
import tech.nodeforia.server.common.data.id.CalculatedFieldId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.limit.LimitedApi;
import tech.nodeforia.server.common.data.plugin.ComponentLifecycleEvent;
import tech.nodeforia.server.common.msg.TbActorMsg;
import tech.nodeforia.server.common.msg.TbMsg;
import tech.nodeforia.server.common.msg.notification.NotificationRuleProcessor;
import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.common.msg.tools.TbRateLimits;
import tech.nodeforia.server.common.stats.TbApiUsageReportClient;
import tech.nodeforia.server.dao.ai.AiModelService;
import tech.nodeforia.server.dao.alarm.AlarmCommentService;
import tech.nodeforia.server.dao.asset.AssetProfileService;
import tech.nodeforia.server.dao.asset.AssetService;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.audit.AuditLogService;
import tech.nodeforia.server.dao.cassandra.CassandraCluster;
import tech.nodeforia.server.dao.cf.CalculatedFieldService;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.dashboard.DashboardService;
import tech.nodeforia.server.dao.device.ClaimDevicesService;
import tech.nodeforia.server.dao.device.DeviceCredentialsService;
import tech.nodeforia.server.dao.device.DeviceProfileService;
import tech.nodeforia.server.dao.device.DeviceService;
import tech.nodeforia.server.dao.domain.DomainService;
import tech.nodeforia.server.dao.edge.EdgeEventService;
import tech.nodeforia.server.dao.edge.EdgeService;
import tech.nodeforia.server.dao.entity.EntityService;
import tech.nodeforia.server.dao.entityview.EntityViewService;
import tech.nodeforia.server.dao.event.EventService;
import tech.nodeforia.server.dao.job.JobService;
import tech.nodeforia.server.dao.mobile.MobileAppBundleService;
import tech.nodeforia.server.dao.mobile.MobileAppService;
import tech.nodeforia.server.dao.nosql.CassandraBufferedRateReadExecutor;
import tech.nodeforia.server.dao.nosql.CassandraBufferedRateWriteExecutor;
import tech.nodeforia.server.dao.notification.NotificationRequestService;
import tech.nodeforia.server.dao.notification.NotificationRuleService;
import tech.nodeforia.server.dao.notification.NotificationTargetService;
import tech.nodeforia.server.dao.notification.NotificationTemplateService;
import tech.nodeforia.server.dao.oauth2.OAuth2ClientService;
import tech.nodeforia.server.dao.ota.OtaPackageService;
import tech.nodeforia.server.dao.pat.ApiKeyService;
import tech.nodeforia.server.dao.queue.QueueService;
import tech.nodeforia.server.dao.queue.QueueStatsService;
import tech.nodeforia.server.dao.relation.RelationService;
import tech.nodeforia.server.dao.resource.ResourceService;
import tech.nodeforia.server.dao.resource.TbResourceDataCache;
import tech.nodeforia.server.dao.rule.RuleChainService;
import tech.nodeforia.server.dao.rule.RuleNodeStateService;
import tech.nodeforia.server.dao.tenant.TbTenantProfileCache;
import tech.nodeforia.server.dao.tenant.TenantProfileService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.dao.timeseries.TimeseriesService;
import tech.nodeforia.server.dao.usagerecord.ApiLimitService;
import tech.nodeforia.server.dao.user.UserService;
import tech.nodeforia.server.dao.widget.WidgetTypeService;
import tech.nodeforia.server.dao.widget.WidgetsBundleService;
import tech.nodeforia.server.queue.discovery.DiscoveryService;
import tech.nodeforia.server.queue.discovery.PartitionService;
import tech.nodeforia.server.queue.discovery.TbServiceInfoProvider;
import tech.nodeforia.server.queue.settings.TbQueueCalculatedFieldSettings;
import tech.nodeforia.server.service.apiusage.TbApiUsageStateService;
import tech.nodeforia.server.service.cf.CalculatedFieldProcessingService;
import tech.nodeforia.server.service.cf.CalculatedFieldQueueService;
import tech.nodeforia.server.service.cf.CalculatedFieldStateService;
import tech.nodeforia.server.service.cf.OwnerService;
import tech.nodeforia.server.service.component.ComponentDiscoveryService;
import tech.nodeforia.server.service.edge.rpc.EdgeRpcService;
import tech.nodeforia.server.service.entitiy.entityview.TbEntityViewService;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;
import tech.nodeforia.server.service.executors.ExternalCallExecutorService;
import tech.nodeforia.server.service.executors.NotificationExecutorService;
import tech.nodeforia.server.service.executors.PubSubRuleNodeExecutorProvider;
import tech.nodeforia.server.service.executors.SharedEventLoopGroupService;
import tech.nodeforia.server.service.mail.MailExecutorService;
import tech.nodeforia.server.service.profile.TbAssetProfileCache;
import tech.nodeforia.server.service.profile.TbDeviceProfileCache;
import tech.nodeforia.server.service.rpc.TbCoreDeviceRpcService;
import tech.nodeforia.server.service.rpc.TbRpcService;
import tech.nodeforia.server.service.rpc.TbRuleEngineDeviceRpcService;
import tech.nodeforia.server.service.session.DeviceSessionCacheService;
import tech.nodeforia.server.service.sms.SmsExecutorService;
import tech.nodeforia.server.service.state.DeviceStateService;
import tech.nodeforia.server.service.telemetry.AlarmSubscriptionService;
import tech.nodeforia.server.service.telemetry.TelemetrySubscriptionService;
import tech.nodeforia.server.service.transport.TbCoreToTransportService;
import tech.nodeforia.server.utils.DebugModeRateLimitsConfig;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ActorSystemContext {

    private static final FutureCallback<Void> RULE_CHAIN_DEBUG_EVENT_ERROR_CALLBACK = new FutureCallback<>() {
        @Override
        public void onSuccess(@Nullable Void event) {

        }

        @Override
        public void onFailure(Throwable th) {
            log.error("Could not save debug Event for Rule Chain", th);
        }
    };
    private static final FutureCallback<Void> RULE_NODE_DEBUG_EVENT_ERROR_CALLBACK = new FutureCallback<>() {
        @Override
        public void onSuccess(@Nullable Void event) {

        }

        @Override
        public void onFailure(Throwable th) {
            log.error("Could not save debug Event for Node", th);
        }
    };

    private static final FutureCallback<Void> CALCULATED_FIELD_DEBUG_EVENT_ERROR_CALLBACK = new FutureCallback<>() {
        @Override
        public void onSuccess(@Nullable Void event) {

        }

        @Override
        public void onFailure(Throwable th) {
            log.error("Could not save debug Event for Calculated Field", th);
        }
    };

    private final ConcurrentMap<TenantId, DebugTbRateLimits> debugPerTenantLimits = new ConcurrentHashMap<>();

    public ConcurrentMap<TenantId, DebugTbRateLimits> getDebugPerTenantLimits() {
        return debugPerTenantLimits;
    }

    @Autowired
    @Getter
    private TbApiUsageStateService apiUsageStateService;

    @Autowired
    @Getter
    private TbApiUsageReportClient apiUsageClient;

    @Autowired
    @Getter
    @Setter
    private TbServiceInfoProvider serviceInfoProvider;

    @Getter
    @Setter
    private ActorService actorService;

    @Autowired
    @Getter
    @Setter
    private ComponentDiscoveryService componentService;

    @Autowired
    @Getter
    private DiscoveryService discoveryService;

    @Autowired
    @Getter
    private DeviceService deviceService;

    @Autowired
    @Getter
    private DeviceProfileService deviceProfileService;

    @Autowired
    @Getter
    private AssetProfileService assetProfileService;

    @Autowired
    @Getter
    private DeviceCredentialsService deviceCredentialsService;

    @Autowired(required = false)
    @Getter
    private DeviceStateManager deviceStateManager;

    @Autowired
    @Getter
    private TbTenantProfileCache tenantProfileCache;

    @Autowired
    @Getter
    private TbDeviceProfileCache deviceProfileCache;

    @Autowired
    @Getter
    private TbAssetProfileCache assetProfileCache;

    @Autowired
    @Getter
    private AssetService assetService;

    @Autowired
    @Getter
    private DashboardService dashboardService;

    @Autowired
    @Getter
    private TenantService tenantService;

    @Autowired
    @Getter
    private TenantProfileService tenantProfileService;

    @Autowired
    @Getter
    private CustomerService customerService;

    @Autowired
    @Getter
    private UserService userService;

    @Autowired
    @Getter
    private RuleChainService ruleChainService;

    @Autowired
    @Getter
    private RuleNodeStateService ruleNodeStateService;

    @Autowired
    @Getter
    private PartitionService partitionService;

    @Autowired
    @Getter
    private TbClusterService clusterService;

    @Autowired
    @Getter
    private TimeseriesService tsService;

    @Autowired
    @Getter
    private AttributesService attributesService;

    @Autowired
    @Getter
    private EventService eventService;

    @Autowired
    @Getter
    private RelationService relationService;

    @Autowired
    @Getter
    private AuditLogService auditLogService;

    @Autowired
    @Getter
    private RuleEngineAiChatModelService aiChatModelService;

    @Autowired
    @Getter
    private AiModelService aiModelService;

    @Autowired
    @Getter
    private EntityViewService entityViewService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private TbEntityViewService tbEntityViewService;

    @Autowired
    @Getter
    private CloudEventService cloudEventService;

    @Lazy
    @Autowired
    @Getter
    private TelemetrySubscriptionService tsSubService;

    @Autowired
    @Getter
    private AlarmSubscriptionService alarmService;

    @Autowired
    @Getter
    private AlarmCommentService alarmCommentService;

    @Autowired
    @Getter
    private JsInvokeService jsInvokeService;

    @Autowired(required = false)
    @Getter
    private TbelInvokeService tbelInvokeService;

    @Autowired
    @Getter
    private MailExecutorService mailExecutor;

    @Autowired
    @Getter
    private SmsExecutorService smsExecutor;

    @Autowired
    @Getter
    private DbCallbackExecutorService dbCallbackExecutor;

    @Autowired
    @Getter
    private ExternalCallExecutorService externalCallExecutorService;

    @Autowired
    @Getter
    private NotificationExecutorService notificationExecutor;

    @Lazy
    @Autowired
    @Getter
    private PubSubRuleNodeExecutorProvider pubSubRuleNodeExecutorProvider;

    @Autowired
    @Getter
    private SharedEventLoopGroupService sharedEventLoopGroupService;

    @Autowired
    @Getter
    private MailService mailService;

    @Autowired
    @Getter
    private SmsService smsService;

    @Autowired
    @Getter
    private SmsSenderFactory smsSenderFactory;

    @Autowired
    @Getter
    private NotificationCenter notificationCenter;

    @Autowired
    @Getter
    private NotificationRuleProcessor notificationRuleProcessor;

    @Autowired
    @Getter
    private NotificationTargetService notificationTargetService;

    @Autowired
    @Getter
    private NotificationTemplateService notificationTemplateService;

    @Autowired
    @Getter
    private NotificationRequestService notificationRequestService;

    @Autowired
    @Getter
    private NotificationRuleService notificationRuleService;

    @Autowired
    @Getter
    private OAuth2ClientService oAuth2ClientService;

    @Autowired
    @Getter
    private DomainService domainService;

    @Autowired
    @Getter
    private MobileAppService mobileAppService;

    @Autowired
    @Getter
    private MobileAppBundleService mobileAppBundleService;

    @Autowired
    @Getter
    private SlackService slackService;

    @Autowired
    @Getter
    private CalculatedFieldService calculatedFieldService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private ClaimDevicesService claimDevicesService;

    //TODO: separate context for TbCore and TbRuleEngine
    @Autowired(required = false)
    @Getter
    private DeviceStateService deviceStateService;

    @Autowired(required = false)
    @Getter
    private DeviceSessionCacheService deviceSessionCacheService;

    @Autowired(required = false)
    @Getter
    private TbCoreToTransportService tbCoreToTransportService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private ApiLimitService apiLimitService;

    @Autowired(required = false)
    @Getter
    private RateLimitService rateLimitService;

    @Autowired(required = false)
    @Getter
    private DebugModeRateLimitsConfig debugModeRateLimitsConfig;

    @Lazy
    @Autowired(required = false)
    @Getter
    private TbQueueCalculatedFieldSettings calculatedFieldSettings;

    /**
     * The following Service will be null if we operate in tb-core mode
     */
    @Lazy
    @Autowired(required = false)
    @Getter
    private TbRuleEngineDeviceRpcService tbRuleEngineDeviceRpcService;

    /**
     * The following Service will be null if we operate in tb-rule-engine mode
     */
    @Lazy
    @Autowired(required = false)
    @Getter
    private TbCoreDeviceRpcService tbCoreDeviceRpcService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private EdgeService edgeService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private EdgeEventService edgeEventService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private EdgeRpcService edgeRpcService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private ResourceService resourceService;

    @Autowired
    @Getter
    private TbResourceDataCache resourceDataCache;

    @Lazy
    @Autowired(required = false)
    @Getter
    private OtaPackageService otaPackageService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private TbRpcService tbRpcService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private QueueService queueService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private QueueStatsService queueStatsService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private WidgetsBundleService widgetsBundleService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private WidgetTypeService widgetTypeService;

    @Lazy
    @Autowired(required = false)
    @Getter
    private EntityService entityService;

    @Autowired(required = false)
    @Getter
    private CalculatedFieldProcessingService calculatedFieldProcessingService;

    @Autowired(required = false)
    @Getter
    private CalculatedFieldStateService calculatedFieldStateService;

    @Autowired(required = false)
    @Getter
    private CalculatedFieldQueueService calculatedFieldQueueService;

    @Autowired
    @Getter
    private JobService jobService;

    @Autowired
    @Getter
    private JobManager jobManager;

    @Autowired
    @Getter
    private ApiKeyService apiKeyService;

    @Autowired
    @Getter
    private OwnerService ownerService;

    @Value("${actors.session.max_concurrent_sessions_per_device:1}")
    @Getter
    private int maxConcurrentSessionsPerDevice;

    @Value("${actors.session.sync.timeout:10000}")
    @Getter
    private long syncSessionTimeout;

    @Value("${actors.rule.chain.error_persist_frequency:3000}")
    @Getter
    private long ruleChainErrorPersistFrequency;

    @Value("${actors.rule.node.error_persist_frequency:3000}")
    @Getter
    private long ruleNodeErrorPersistFrequency;

    @Value("${actors.statistics.enabled:true}")
    @Getter
    private boolean statisticsEnabled;

    @Value("${actors.statistics.persist_frequency:3600000}")
    @Getter
    private long statisticsPersistFrequency;

    @Value("${edges.enabled:true}")
    @Getter
    private boolean edgesEnabled;

    @Value("${cache.type:caffeine}")
    @Getter
    private String cacheType;

    @Getter
    private boolean localCacheType;

    @Value("${actors.rule.external.ssrf_protection_enabled:false}")
    private boolean ssrfProtectionEnabled;

    @Value("${actors.rule.external.ssrf_additional_blocked_hosts:}")
    private List<String> ssrfAdditionalBlockedHosts;

    @Value("${actors.rule.external.ssrf_allowed_hosts:}")
    private List<String> ssrfAllowedHosts;

    @PostConstruct
    public void init() {
        this.localCacheType = "caffeine".equals(cacheType);
        SsrfProtectionValidator.setEnabled(ssrfProtectionEnabled);
        SsrfProtectionValidator.setAdditionalBlockedHosts(ssrfAdditionalBlockedHosts);
        SsrfProtectionValidator.setAllowedHosts(ssrfAllowedHosts);
        if (!ssrfProtectionEnabled) {
            log.warn("SSRF protection for external rule nodes is DISABLED. This allows rule chains to make HTTP requests to " +
                    "internal/private network addresses including cloud metadata endpoints. It is strongly recommended to " +
                    "enable SSRF protection by setting SSRF_PROTECTION_ENABLED=true. If your rule chains need to access " +
                    "devices on local networks, use SSRF_ALLOWED_HOSTS to whitelist specific addresses or ranges.");
        }
    }

    @Value("${actors.tenant.create_components_on_init:true}")
    @Getter
    private boolean tenantComponentsInitEnabled;

    @Value("${actors.rule.allow_system_mail_service:true}")
    @Getter
    private boolean allowSystemMailService;

    @Value("${actors.rule.allow_system_sms_service:true}")
    @Getter
    private boolean allowSystemSmsService;

    @Value("${transport.sessions.inactivity_timeout:300000}")
    @Getter
    private long sessionInactivityTimeout;

    @Value("${transport.sessions.report_timeout:3000}")
    @Getter
    private long sessionReportTimeout;

    @Value("${actors.rpc.submit_strategy:BURST}")
    @Getter
    private String rpcSubmitStrategy;

    @Value("${actors.rpc.close_session_on_rpc_delivery_timeout:false}")
    @Getter
    private boolean closeTransportSessionOnRpcDeliveryTimeout;

    @Value("${actors.rpc.response_timeout_ms:30000}")
    @Getter
    private long rpcResponseTimeout;

    @Value("${actors.rpc.max_retries:5}")
    @Getter
    private int maxRpcRetries;

    @Value("${actors.rule.external.force_ack:false}")
    @Getter
    private boolean externalNodeForceAck;

    @Value("${state.rule.node.deviceState.rateLimit:1:1,30:60,60:3600}")
    @Getter
    private String deviceStateNodeRateLimitConfig;

    @Value("${actors.calculated_fields.calculation_timeout:5}")
    @Getter
    private long cfCalculationResultTimeout;

    @Autowired
    @Getter
    private MqttClientSettings mqttClientSettings;

    @Autowired(required = false)
    @Getter
    private TbHttpClientSettings tbHttpClientSettings;

    @Getter
    @Setter
    private TbActorSystem actorSystem;

    @Setter
    private TbActorRef appActor;

    @Getter
    @Setter
    private TbActorRef statsActor;

    @Autowired(required = false)
    @Getter
    private CassandraCluster cassandraCluster;

    @Autowired(required = false)
    @Getter
    private CassandraBufferedRateReadExecutor cassandraBufferedRateReadExecutor;

    @Autowired(required = false)
    @Getter
    private CassandraBufferedRateWriteExecutor cassandraBufferedRateWriteExecutor;

    @Autowired(required = false)
    @Getter
    private RedisTemplate<String, Object> redisTemplate;

    public ScheduledExecutorService getScheduler() {
        return actorSystem.getScheduler();
    }

    public void persistError(TenantId tenantId, EntityId entityId, String method, Exception e) {
        eventService.saveAsync(ErrorEvent.builder()
                .tenantId(tenantId)
                .entityId(entityId.getId())
                .serviceId(getServiceId())
                .method(method)
                .error(toString(e)).build());
    }

    public void persistLifecycleEvent(TenantId tenantId, EntityId entityId, ComponentLifecycleEvent lcEvent, Exception e) {
        LifecycleEvent.LifecycleEventBuilder event = LifecycleEvent.builder()
                .tenantId(tenantId)
                .entityId(entityId.getId())
                .serviceId(getServiceId())
                .lcEventType(lcEvent.name());

        if (e != null) {
            event.success(false).error(toString(e));
        } else {
            event.success(true);
        }

        eventService.saveAsync(event.build());
    }

    private String toString(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    public TopicPartitionInfo resolve(ServiceType serviceType, TenantId tenantId, EntityId entityId) {
        return partitionService.resolve(serviceType, tenantId, entityId);
    }

    public TopicPartitionInfo resolve(ServiceType serviceType, String queueName, TenantId tenantId, EntityId entityId) {
        return partitionService.resolve(serviceType, queueName, tenantId, entityId);
    }

    public TopicPartitionInfo resolve(TenantId tenantId, EntityId entityId, TbMsg msg) {
        return partitionService.resolve(ServiceType.TB_RULE_ENGINE, msg.getQueueName(), tenantId, entityId, msg.getPartition());
    }

    public String getServiceId() {
        return serviceInfoProvider.getServiceId();
    }

    public void persistDebugInput(TenantId tenantId, EntityId entityId, TbMsg tbMsg, String relationType) {
        persistDebugAsync(tenantId, entityId, "IN", tbMsg, relationType, null, null);
    }

    public void persistDebugInput(TenantId tenantId, EntityId entityId, TbMsg tbMsg, String relationType, Throwable error) {
        persistDebugAsync(tenantId, entityId, "IN", tbMsg, relationType, error, null);
    }

    public void persistDebugOutput(TenantId tenantId, EntityId entityId, TbMsg tbMsg, String relationType, Throwable error, String failureMessage) {
        persistDebugAsync(tenantId, entityId, "OUT", tbMsg, relationType, error, failureMessage);
    }

    public void persistDebugOutput(TenantId tenantId, EntityId entityId, TbMsg tbMsg, String relationType, Throwable error) {
        persistDebugAsync(tenantId, entityId, "OUT", tbMsg, relationType, error, null);
    }

    public void persistDebugOutput(TenantId tenantId, EntityId entityId, TbMsg tbMsg, String relationType) {
        persistDebugAsync(tenantId, entityId, "OUT", tbMsg, relationType, null, null);
    }

    private void persistDebugAsync(TenantId tenantId, EntityId entityId, String type, TbMsg tbMsg, String relationType, Throwable error, String failureMessage) {
        if (checkLimits(tenantId, tbMsg, error)) {
            try {
                RuleNodeDebugEvent.RuleNodeDebugEventBuilder event = RuleNodeDebugEvent.builder()
                        .tenantId(tenantId)
                        .entityId(entityId.getId())
                        .serviceId(getServiceId())
                        .eventType(type)
                        .eventEntity(tbMsg.getOriginator())
                        .msgId(tbMsg.getId())
                        .msgType(tbMsg.getType())
                        .dataType(tbMsg.getDataType().name())
                        .relationType(relationType)
                        .data(tbMsg.getData())
                        .metadata(JacksonUtil.toString(tbMsg.getMetaData().getData()));

                if (error != null) {
                    event.error(toString(error));
                } else if (failureMessage != null) {
                    event.error(failureMessage);
                }

                ListenableFuture<Void> future = eventService.saveAsync(event.build());
                Futures.addCallback(future, RULE_NODE_DEBUG_EVENT_ERROR_CALLBACK, MoreExecutors.directExecutor());
            } catch (IllegalArgumentException ex) {
                log.warn("Failed to persist rule node debug message", ex);
            }
        }
    }

    private boolean checkLimits(TenantId tenantId, TbMsg tbMsg, Throwable error) {
        if (debugModeRateLimitsConfig.isRuleChainDebugPerTenantLimitsEnabled()) {
            DebugTbRateLimits debugTbRateLimits = debugPerTenantLimits.computeIfAbsent(tenantId, id ->
                    new DebugTbRateLimits(new TbRateLimits(debugModeRateLimitsConfig.getRuleChainDebugPerTenantLimitsConfiguration()), false));

            if (!debugTbRateLimits.getTbRateLimits().tryConsume()) {
                if (!debugTbRateLimits.isRuleChainEventSaved()) {
                    persistRuleChainDebugModeEvent(tenantId, tbMsg.getRuleChainId(), error);
                    debugTbRateLimits.setRuleChainEventSaved(true);
                }
                if (log.isTraceEnabled()) {
                    log.trace("[{}] Tenant level debug mode rate limit detected: {}", tenantId, tbMsg);
                }
                return false;
            }
        }
        return true;
    }

    private void persistRuleChainDebugModeEvent(TenantId tenantId, EntityId entityId, Throwable error) {
        RuleChainDebugEvent.RuleChainDebugEventBuilder event = RuleChainDebugEvent.builder()
                .tenantId(tenantId)
                .entityId(entityId.getId())
                .serviceId(getServiceId())
                .message("Reached debug mode rate limit!");
        if (error != null) {
            event.error(toString(error));
        }

        ListenableFuture<Void> future = eventService.saveAsync(event.build());
        Futures.addCallback(future, RULE_CHAIN_DEBUG_EVENT_ERROR_CALLBACK, MoreExecutors.directExecutor());
    }

    public void persistCalculatedFieldDebugError(CalculatedFieldException cfe) {
        String message;
        if (cfe.getErrorMessage() != null) {
            message = cfe.getErrorMessage();
        } else if (cfe.getCause() != null) {
            message = cfe.getCause().getMessage();
        } else {
            message = "N/A";
        }
        persistCalculatedFieldDebugEvent(cfe.getCtx().getTenantId(), cfe.getCtx().getCfId(), cfe.getEventEntity(), cfe.getArguments(), cfe.getMsgId(), cfe.getMsgType(), null, message);
    }

    public void persistCalculatedFieldDebugEvent(TenantId tenantId, CalculatedFieldId calculatedFieldId, EntityId entityId, JsonNode arguments, UUID tbMsgId, String tbMsgType, String result, String errorMessage) {
        if (checkLimits(tenantId)) {
            try {
                CalculatedFieldDebugEvent.CalculatedFieldDebugEventBuilder eventBuilder = CalculatedFieldDebugEvent.builder()
                        .tenantId(tenantId)
                        .entityId(calculatedFieldId.getId())
                        .serviceId(getServiceId())
                        .calculatedFieldId(calculatedFieldId)
                        .eventEntity(entityId);
                if (tbMsgId != null) {
                    eventBuilder.msgId(tbMsgId);
                }
                if (tbMsgType != null) {
                    eventBuilder.msgType(tbMsgType);
                }
                if (arguments != null && !arguments.isEmpty()) {
                    eventBuilder.arguments(JacksonUtil.toString(arguments));
                }
                if (result != null) {
                    eventBuilder.result(result);
                }
                if (errorMessage != null) {
                    eventBuilder.error(errorMessage);
                }
                CalculatedFieldDebugEvent event = eventBuilder.build();
                log.debug("Persisting calculated field debug event: {}", event);
                ListenableFuture<Void> future = eventService.saveAsync(event);
                Futures.addCallback(future, CALCULATED_FIELD_DEBUG_EVENT_ERROR_CALLBACK, MoreExecutors.directExecutor());
            } catch (IllegalArgumentException ex) {
                log.warn("Failed to persist calculated field debug message", ex);
            }
        }
    }

    private boolean checkLimits(TenantId tenantId) {
        if (debugModeRateLimitsConfig.isCalculatedFieldDebugPerTenantLimitsEnabled() &&
            !rateLimitService.checkRateLimit(LimitedApi.CALCULATED_FIELD_DEBUG_EVENTS, (Object) tenantId, debugModeRateLimitsConfig.getCalculatedFieldDebugPerTenantLimitsConfiguration())) {
            log.trace("[{}] Calculated field debug event limits exceeded!", tenantId);
            return false;
        }
        return true;
    }

    public static Exception toException(Throwable error) {
        return Exception.class.isInstance(error) ? (Exception) error : new Exception(error);
    }

    public void tell(TbActorMsg tbActorMsg) {
        appActor.tell(tbActorMsg);
    }

    public void tellWithHighPriority(TbActorMsg tbActorMsg) {
        appActor.tellWithHighPriority(tbActorMsg);
    }

    public ScheduledFuture<?> schedulePeriodicMsgWithDelay(TbActorRef ctx, TbActorMsg msg, long delayInMs, long periodInMs) {
        log.debug("Scheduling periodic msg {} every {} ms with delay {} ms", msg, periodInMs, delayInMs);
        return getScheduler().scheduleWithFixedDelay(() -> ctx.tell(msg), delayInMs, periodInMs, TimeUnit.MILLISECONDS);
    }

    public ScheduledFuture<?> scheduleMsgWithDelay(TbActorRef ctx, TbActorMsg msg, long delayInMs) {
        log.debug("Scheduling msg {} with delay {} ms", msg, delayInMs);
        if (delayInMs > 0) {
            return getScheduler().schedule(() -> ctx.tell(msg), delayInMs, TimeUnit.MILLISECONDS);
        } else {
            ctx.tell(msg);
            return null;
        }
    }

}
