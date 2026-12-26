// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.section;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageDataIterable;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.SectionUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@TbCoreComponent
public class SectionEdgeProcessor extends BaseEdgeProcessor {

    private final Object sectionLock = new Object();

    public ListenableFuture<Void> processSectionMsgFromEdge(TenantId tenantId, Edge edge, SectionUpdateMsg sectionUpdateMsg) {
        SectionSyncPayload payload;
        try {
            payload = JacksonUtil.fromString(sectionUpdateMsg.getEntity(), SectionSyncPayload.class, true);
        } catch (Exception e) {
            return Futures.immediateFailedFuture(new DataValidationException("Invalid SectionUpdateMsg JSON: " + e.getMessage()));
        }
        if (payload == null || payload.getId() == null || payload.getCustomerId() == null) {
            return Futures.immediateFailedFuture(new DataValidationException("SectionUpdateMsg requires id and customerId"));
        }
        try {
            if (!payload.getId().getId().equals(new java.util.UUID(sectionUpdateMsg.getIdMSB(), sectionUpdateMsg.getIdLSB()))) {
                throw new DataValidationException("SectionUpdateMsg id header does not match payload id");
            }
            if (payload.getTenantId() != null && !payload.getTenantId().equals(tenantId)) {
                throw new DataValidationException("SectionUpdateMsg belongs to another tenant");
            }
            if (edge.getCustomerId() == null || edge.getCustomerId().isNullUid()
                    || !edge.getCustomerId().equals(payload.getCustomerId())) {
                throw new DataValidationException("Edge can only replicate sections of its own customer");
            }
            boolean deleted = sectionUpdateMsg.getMsgType() == UpdateMsgType.ENTITY_DELETED_RPC_MESSAGE || payload.isDeleted();
            if (sectionUpdateMsg.getMsgType() == UpdateMsgType.UNRECOGNIZED) {
                return handleUnsupportedMsgType(sectionUpdateMsg.getMsgType());
            }
            edgeSynchronizationManager.getEdgeId().set(edge.getId());
            try {
                Section existingBefore;
                Section applied;
                synchronized (sectionLock) {
                    existingBefore = edgeCtx.getSectionService()
                            .findSectionByIdIncludingDeleted(tenantId, payload.getId());
                    Section incoming = payload.toSection();
                    incoming.setTenantId(tenantId);
                    incoming.setDeleted(deleted);
                    applied = edgeCtx.getSectionService().applySectionSync(tenantId, incoming, deleted);
                }
                SectionSyncPayload appliedPayload = SectionSyncPayload.fromSection(applied,
                        Boolean.TRUE.equals(applied.getDeleted()));
                EdgeEventActionType action;
                if (Boolean.TRUE.equals(applied.getDeleted())) {
                    action = EdgeEventActionType.DELETED;
                } else if (existingBefore == null) {
                    action = EdgeEventActionType.ADDED;
                } else {
                    action = EdgeEventActionType.UPDATED;
                }
                // Includes the source edge: if the Cloud winner is newer, the source receives it and converges.
                ListenableFuture<Void> future = propagateToCustomerEdges(tenantId, applied.getCustomerId(),
                        action, appliedPayload, null);
                return future;
            } finally {
                edgeSynchronizationManager.getEdgeId().remove();
            }
        } catch (DataValidationException e) {
            return Futures.immediateFailedFuture(e);
        } catch (Exception e) {
            log.error("[{}] Failed to apply section [{}] from edge [{}]", tenantId, payload.getId(), edge.getId(), e);
            return Futures.immediateFailedFuture(e);
        }
    }

    private ListenableFuture<Void> propagateToCustomerEdges(TenantId tenantId, CustomerId customerId,
                                                            EdgeEventActionType action, SectionSyncPayload payload,
                                                            EdgeId excludeEdgeId) {
        List<ListenableFuture<Void>> futures = new ArrayList<>();
        PageDataIterable<Edge> edges = new PageDataIterable<>(
                link -> edgeCtx.getEdgeService().findEdgesByTenantIdAndCustomerId(tenantId, customerId, link), 1024);
        for (Edge edge : edges) {
            if (excludeEdgeId != null && edge.getId().equals(excludeEdgeId)) {
                continue;
            }
            EdgeEvent event = EdgeUtils.constructEdgeEvent(tenantId, edge.getId(), EdgeEventType.SECTION,
                    action, payload.getId().getId(), JacksonUtil.valueToTree(payload));
            futures.add(edgeCtx.getEdgeEventService().saveAsync(event));
        }
        return Futures.transform(Futures.allAsList(futures), voids -> null, dbCallbackExecutorService);
    }

    @Override
    public ListenableFuture<Void> processEntityNotification(TenantId tenantId, TransportProtos.EdgeNotificationMsgProto edgeNotificationMsg) {
        try {
            EdgeEventActionType actionType = EdgeEventActionType.valueOf(edgeNotificationMsg.getAction());
            EdgeId originatorEdgeId = safeGetEdgeId(edgeNotificationMsg.getOriginatorEdgeIdMSB(),
                    edgeNotificationMsg.getOriginatorEdgeIdLSB());
            SectionSyncPayload payload = JacksonUtil.fromString(edgeNotificationMsg.getBody(),
                    SectionSyncPayload.class, true);
            if (payload == null || payload.getId() == null || payload.getCustomerId() == null) {
                log.warn("[{}] Ignoring SECTION edge notification without valid payload body [{}]",
                        tenantId, edgeNotificationMsg);
                return Futures.immediateFuture(null);
            }
            boolean deleted = actionType == EdgeEventActionType.DELETED || payload.isDeleted();
            if (deleted && actionType != EdgeEventActionType.DELETED) {
                actionType = EdgeEventActionType.DELETED;
            }
            payload.setDeleted(deleted);
            return propagateToCustomerEdges(tenantId, payload.getCustomerId(), actionType, payload, originatorEdgeId);
        } catch (Exception e) {
            log.error("[{}] Failed to process SECTION edge notification [{}]", tenantId, edgeNotificationMsg, e);
            return Futures.immediateFuture(null);
        }
    }

    @Override
    public DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        SectionSyncPayload payload = null;
        if (edgeEvent.getBody() != null) {
            try {
                payload = JacksonUtil.fromString(edgeEvent.getBody().toString(), SectionSyncPayload.class, true);
            } catch (Exception e) {
                log.warn("Can't parse section edge event body [{}]", edgeEvent.getBody(), e);
            }
        }
        if (payload == null && edgeEvent.getEntityId() != null) {
            Section section = edgeCtx.getSectionService()
                    .findSectionByIdIncludingDeleted(edgeEvent.getTenantId(), new SectionId(edgeEvent.getEntityId()));
            if (section != null) {
                payload = SectionSyncPayload.fromSection(section, edgeEvent.getAction() == EdgeEventActionType.DELETED);
            }
        }
        if (payload == null || payload.getId() == null) {
            log.info("Skipping SECTION edge event without resolvable payload [{}]", edgeEvent);
            return null;
        }
        boolean deleted = edgeEvent.getAction() == EdgeEventActionType.DELETED || payload.isDeleted();
        payload.setDeleted(deleted);
        UpdateMsgType msgType = getUpdateMsgType(edgeEvent.getAction());
        SectionUpdateMsg sectionUpdateMsg = EdgeMsgConstructorUtils.constructSectionUpdateMsg(msgType, payload);
        return DownlinkMsg.newBuilder()
                .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                .addSectionUpdateMsg(sectionUpdateMsg)
                .build();
    }

    @Override
    public EdgeEventType getEdgeEventType() {
        return EdgeEventType.SECTION;
    }
}
