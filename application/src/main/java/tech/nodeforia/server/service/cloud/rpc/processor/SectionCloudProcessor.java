// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.gen.edge.v1.SectionUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@TbCoreComponent
public class SectionCloudProcessor extends BaseEdgeProcessor {

    private final Object sectionLock = new Object();
    private final Set<UUID> fullSyncSeenIds = ConcurrentHashMap.newKeySet();
    private volatile boolean fullSyncInProgress = false;

    public void startFullSync() {
        fullSyncSeenIds.clear();
        fullSyncInProgress = true;
    }

    public void completeFullSync(TenantId tenantId, CustomerId edgeCustomerId) {
        if (!fullSyncInProgress) {
            return;
        }
        fullSyncInProgress = false;
        Set<UUID> keepIds = new HashSet<>(fullSyncSeenIds);
        fullSyncSeenIds.clear();
        if (edgeCustomerId == null || edgeCustomerId.isNullUid()) {
            return;
        }
        try {
            synchronized (sectionLock) {
                edgeCtx.getSectionService().reconcileCustomerSections(tenantId, edgeCustomerId, keepIds);
            }
        } catch (Exception e) {
            log.error("[{}] Failed to reconcile sections for customer [{}]", tenantId, edgeCustomerId, e);
        }
    }

    public ListenableFuture<Void> processSectionMsgFromCloud(TenantId tenantId, CustomerId edgeCustomerId,
                                                             SectionUpdateMsg sectionUpdateMsg) {
        SectionSyncPayload payload;
        try {
            payload = JacksonUtil.fromString(sectionUpdateMsg.getEntity(), SectionSyncPayload.class, true);
        } catch (Exception e) {
            log.warn("[{}] Ignoring invalid SectionUpdateMsg JSON [{}]", tenantId, sectionUpdateMsg.getEntity(), e);
            return Futures.immediateFuture(null);
        }
        if (payload == null || payload.getId() == null) {
            log.warn("[{}] Ignoring SectionUpdateMsg without payload/id", tenantId);
            return Futures.immediateFuture(null);
        }
        UUID idFromHeader = new UUID(sectionUpdateMsg.getIdMSB(), sectionUpdateMsg.getIdLSB());
        if (!payload.getId().getId().equals(idFromHeader)) {
            log.warn("[{}] Ignoring SectionUpdateMsg with mismatched id header [{}] vs payload [{}]",
                    tenantId, idFromHeader, payload.getId());
            return Futures.immediateFuture(null);
        }
        if (payload.getTenantId() != null && !payload.getTenantId().equals(tenantId)) {
            log.warn("[{}] Ignoring SectionUpdateMsg for another tenant [{}]", tenantId, payload.getTenantId());
            return Futures.immediateFuture(null);
        }
        if (edgeCustomerId == null || edgeCustomerId.isNullUid()
                || payload.getCustomerId() == null || !edgeCustomerId.equals(payload.getCustomerId())) {
            log.warn("[{}] Ignoring SectionUpdateMsg for customer [{}] not owned by the Edge customer [{}]",
                    tenantId, payload.getCustomerId(), edgeCustomerId);
            return Futures.immediateFuture(null);
        }
        try {
            cloudSynchronizationManager.getSync().set(true);
            boolean deleted = sectionUpdateMsg.getMsgType() == UpdateMsgType.ENTITY_DELETED_RPC_MESSAGE
                    || payload.isDeleted();
            if (sectionUpdateMsg.getMsgType() == UpdateMsgType.UNRECOGNIZED) {
                return handleUnsupportedMsgType(sectionUpdateMsg.getMsgType());
            }
            Section section = payload.toSection();
            section.setTenantId(tenantId);
            section.setDeleted(deleted);
            synchronized (sectionLock) {
                edgeCtx.getSectionService().applySectionSync(tenantId, section, deleted);
            }
            if (fullSyncInProgress && !deleted) {
                fullSyncSeenIds.add(section.getId().getId());
            }
            return Futures.immediateFuture(null);
        } catch (Exception e) {
            log.error("[{}] Failed to apply section [{}] from cloud", tenantId, payload.getId(), e);
            return Futures.immediateFailedFuture(e);
        } finally {
            cloudSynchronizationManager.getSync().remove();
        }
    }

    @Override
    public UplinkMsg convertCloudEventToUplink(CloudEvent cloudEvent) {
        SectionSyncPayload payload = null;
        if (cloudEvent.getEntityBody() != null) {
            try {
                payload = JacksonUtil.fromString(cloudEvent.getEntityBody().toString(), SectionSyncPayload.class, true);
            } catch (Exception e) {
                log.warn("Can't parse section cloud event body [{}]", cloudEvent.getEntityBody(), e);
            }
        }
        if (payload == null && cloudEvent.getEntityId() != null) {
            Section section = edgeCtx.getSectionService()
                    .findSectionByIdIncludingDeleted(cloudEvent.getTenantId(), new SectionId(cloudEvent.getEntityId()));
            if (section != null) {
                payload = SectionSyncPayload.fromSection(section,
                        cloudEvent.getAction() == EdgeEventActionType.DELETED);
            }
        }
        if (payload == null || payload.getId() == null) {
            log.info("Skipping SECTION cloud event without a resolvable section [{}]", cloudEvent);
            return null;
        }
        boolean deleted = cloudEvent.getAction() == EdgeEventActionType.DELETED || payload.isDeleted();
        payload.setDeleted(deleted);
        UpdateMsgType msgType = switch (cloudEvent.getAction()) {
            case ADDED -> UpdateMsgType.ENTITY_CREATED_RPC_MESSAGE;
            case UPDATED -> UpdateMsgType.ENTITY_UPDATED_RPC_MESSAGE;
            case DELETED -> UpdateMsgType.ENTITY_DELETED_RPC_MESSAGE;
            default -> null;
        };
        if (msgType == null) {
            log.warn("Unsupported section cloud event action [{}]", cloudEvent.getAction());
            return null;
        }
        SectionUpdateMsg sectionUpdateMsg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(msgType, payload);
        return UplinkMsg.newBuilder()
                .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                .addSectionUpdateMsg(sectionUpdateMsg)
                .build();
    }

    @Override
    public CloudEventType getCloudEventType() {
        return CloudEventType.SECTION;
    }
}
