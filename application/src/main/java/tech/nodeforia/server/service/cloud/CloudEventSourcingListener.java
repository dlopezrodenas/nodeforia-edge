// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.alarm.Alarm;
import tech.nodeforia.server.common.data.alarm.AlarmComment;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.relation.EntityRelation;
import tech.nodeforia.server.common.data.relation.RelationTypeGroup;
import tech.nodeforia.server.common.data.rpc.Rpc;
import tech.nodeforia.server.common.data.rpc.RpcStatus;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.dao.cloud.CloudSynchronizationManager;
import tech.nodeforia.server.dao.eventsourcing.ActionEntityEvent;
import tech.nodeforia.server.dao.eventsourcing.DeleteEntityEvent;
import tech.nodeforia.server.dao.eventsourcing.RelationActionEvent;
import tech.nodeforia.server.dao.eventsourcing.SaveEntityEvent;
import tech.nodeforia.server.dao.tenant.TenantService;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * This event listener does not support async event processing because relay on ThreadLocal
 * Another possible approach is to implement a special annotation and a bunch of classes similar to TransactionalApplicationListener
 * This class is the simplest approach to maintain cloud synchronization within the single class.
 * <p>
 * For async event publishers, you have to decide whether publish event on creating async task in the same thread where dao method called
 * @Autowired
 * EdgeEventSynchronizationManager edgeSynchronizationManager
 * ...
 *   //some async write action make future
 *   if (!edgeSynchronizationManager.isSync()) {
 *     future.addCallback(eventPublisher.publishEvent(...))
 *   }
 * */
@Component
@RequiredArgsConstructor
@Slf4j
public class CloudEventSourcingListener {

    private final TbClusterService tbClusterService;
    private final TenantService tenantService;
    private final CloudSynchronizationManager cloudSynchronizationManager;

    private static final List<EntityType> COMMON_ENTITY_TYPES = Arrays.asList(
            EntityType.DEVICE,
            EntityType.DEVICE_PROFILE,
            EntityType.ENTITY_VIEW,
            EntityType.ASSET,
            EntityType.ASSET_PROFILE,
            EntityType.DASHBOARD,
            EntityType.RULE_CHAIN,
            EntityType.TB_RESOURCE,
            EntityType.CALCULATED_FIELD,
            EntityType.USER,
            EntityType.AI_MODEL,
            EntityType.API_KEY);

    private final List<EntityType> supportableEntityTypes = new ArrayList<>(COMMON_ENTITY_TYPES) {{
        add(EntityType.ALARM);
    }};

    private final List<EntityType> baseEventSupportableEntityTypes = new ArrayList<>(COMMON_ENTITY_TYPES);

    @PostConstruct
    public void init() {
        log.info("EdgeEventSourcingListener initiated");
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void handleEvent(SaveEntityEvent<?> event) {
        if (cloudSynchronizationManager.isSync()) {
            return;
        }
        try {
            if (event.getEntityId() != null && !baseEventSupportableEntityTypes.contains(event.getEntityId().getEntityType())
                    && !(event.getEntity() instanceof AlarmComment)
                    && !(event.getEntity() instanceof Rpc)
                    && !(event.getEntity() instanceof Section)) {
                return;
            }
            log.trace("SaveEntityEvent called: {}", event);
            boolean isCreated = Boolean.TRUE.equals(event.getCreated());
            String body = getBodyMsgForSaveEntityEvent(event.getEntity());
            CloudEventType cloudEventType = getCloudEventTypeForEntityEvent(event.getEntity());
            EdgeEventActionType action = getActionForEntityEvent(event.getEntity(), isCreated);
            EntityId entityId = event.getEntity() instanceof Rpc rpc ? rpc.getDeviceId()
                    : (event.getEntity() instanceof Section ? null : event.getEntityId());
            tbClusterService.sendNotificationMsgToCloud(event.getTenantId(), entityId,
                    body, cloudEventType, action);
        } catch (Exception e) {
            log.error("failed to process SaveEntityEvent: {}", event);
        }
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void handleEvent(DeleteEntityEvent<?> event) {
        if (cloudSynchronizationManager.isSync()) {
            return;
        }
        TenantId tenantId = event.getTenantId();
        if (!tenantId.isSysTenantId() && !tenantService.tenantExists(tenantId)) {
            log.debug("[{}] Ignoring DeleteEntityEvent because tenant does not exist: {}", tenantId, event);
            return;
        }
        try {
            if (event.getEntityId() != null && !supportableEntityTypes.contains(event.getEntityId().getEntityType())
                    && !(event.getEntity() instanceof AlarmComment)
                    && !(event.getEntity() instanceof Rpc)
                    && !(event.getEntity() instanceof Section)) {
                return;
            }
            log.trace("DeleteEntityEvent called: {}", event);
            String body = getBodyMsgForDeleteEntityEvent(event.getEntity());
            CloudEventType type = getCloudEventTypeForEntityEvent(event.getEntity());
            EdgeEventActionType actionType = getEdgeEventActionTypeForEntityEvent(event.getEntity());
            EntityId entityId = getNfTargetEntityId(event);
            tbClusterService.sendNotificationMsgToCloud(event.getTenantId(), entityId,
                    body, type, actionType);
        } catch (Exception e) {
            log.error("failed to process DeleteEntityEvent: {}", event, e);
        }
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void handleEvent(ActionEntityEvent<?> event) {
        if (cloudSynchronizationManager.isSync()) {
            return;
        }
        try {
            if (event.getEntityId() != null && !baseEventSupportableEntityTypes.contains(event.getEntityId().getEntityType())) {
                return;
            }
            log.trace("ActionEntityEvent called: {}", event);
            tbClusterService.sendNotificationMsgToCloud(event.getTenantId(), event.getEntityId(),
                    event.getBody(), null, EdgeUtils.getEdgeEventActionTypeByActionType(event.getActionType()));
        } catch (Exception e) {
            log.error("failed to process ActionEntityEvent: {}", event);
        }
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void handleEvent(RelationActionEvent event) {
        if (cloudSynchronizationManager.isSync()) {
            return;
        }
        try {
            EntityRelation relation = event.getRelation();
            if (relation == null) {
                log.trace("[{}] skipping RelationActionEvent event in case relation is null: {}", event.getTenantId(), event);
                return;
            }
            if (!RelationTypeGroup.COMMON.equals(relation.getTypeGroup())) {
                log.trace("[{}] skipping RelationActionEvent event in case NOT COMMON relation type group: {}", event.getTenantId(), event);
                return;
            }
            log.trace("RelationActionEvent called: {}", event);
            tbClusterService.sendNotificationMsgToCloud(event.getTenantId(), null,
                    JacksonUtil.toString(event.getRelation()), CloudEventType.RELATION, EdgeUtils.getEdgeEventActionTypeByActionType(event.getActionType()));
        } catch (Exception e) {
            log.error("failed to process RelationActionEvent: {}", event);
        }
    }

    private EntityId getNfTargetEntityId(DeleteEntityEvent<?> event) {
        if (event.getEntity() instanceof Rpc rpc) {
            return rpc.getDeviceId();
        }
        return event.getEntityId();
    }

    private CloudEventType getCloudEventTypeForEntityEvent(Object entity) {
        if (entity instanceof AlarmComment) {
            return CloudEventType.ALARM_COMMENT;
        } else if (entity instanceof Rpc) {
            return CloudEventType.DEVICE;
        } else if (entity instanceof Section) {
            return CloudEventType.SECTION;
        }
        return null;
    }

    private EdgeEventActionType getEdgeEventActionTypeForEntityEvent(Object entity) {
        if (entity instanceof AlarmComment) {
            return EdgeEventActionType.DELETED_COMMENT;
        } else if (entity instanceof Alarm) {
            return EdgeEventActionType.ALARM_DELETE;
        } else if (entity instanceof Rpc) {
            return EdgeEventActionType.RPC_CALL;
        }
        return EdgeEventActionType.DELETED;
    }

    private String getBodyMsgForSaveEntityEvent(Object entity) {
        if (entity instanceof AlarmComment) {
            return JacksonUtil.toString(entity);
        }
        if (entity instanceof Rpc rpc) {
            // RPC v2 (persistent) status sync Edge -> Cloud. Reuses the DEVICE/RPC_CALL uplink channel;
            // the cloud Rpc entity shares the same id (== request UUID), so it can be located and updated.
            ObjectNode body = JacksonUtil.newObjectNode();
            body.put("requestUUID", rpc.getId().getId().toString());
            body.put("rpcStatus", rpc.getStatus().name());
            if (rpc.getResponse() != null) {
                // serialized as a JSON string: the uplink reads "response" via asText(), which is empty for object nodes
                body.put("response", JacksonUtil.toString(rpc.getResponse()));
            }
            return JacksonUtil.toString(body);
        }
        if (entity instanceof Section section) {
            return JacksonUtil.toString(SectionSyncPayload.fromSection(section, Boolean.TRUE.equals(section.getDeleted())));
        }
        return null;
    }

    private String getBodyMsgForDeleteEntityEvent(Object entity) {
        if (entity instanceof Rpc rpc) {
            // RPC v2 (persistent) delete propagation Edge -> Cloud over the DEVICE/RPC_CALL channel.
            ObjectNode body = JacksonUtil.newObjectNode();
            body.put("requestUUID", rpc.getId().getId().toString());
            body.put("rpcStatus", RpcStatus.DELETED.name());
            return JacksonUtil.toString(body);
        }
        if (entity instanceof Section section) {
            return JacksonUtil.toString(SectionSyncPayload.fromSection(section, true));
        }
        return JacksonUtil.toString(entity);
    }

    private EdgeEventActionType getActionForEntityEvent(Object entity, boolean isCreated) {
        if (entity instanceof AlarmComment) {
            return isCreated ? EdgeEventActionType.ADDED_COMMENT : EdgeEventActionType.UPDATED_COMMENT;
        } else if (entity instanceof Rpc) {
            return EdgeEventActionType.RPC_CALL;
        } else if (entity instanceof Section) {
            return Boolean.TRUE.equals(((Section) entity).getDeleted())
                    ? EdgeEventActionType.DELETED
                    : (isCreated ? EdgeEventActionType.ADDED : EdgeEventActionType.UPDATED);
        }
        return isCreated ? EdgeEventActionType.ADDED : EdgeEventActionType.UPDATED;
    }

}
