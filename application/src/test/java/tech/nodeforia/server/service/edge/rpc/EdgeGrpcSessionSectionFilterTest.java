/**
 * Copyright © 2026-2026 Diego López Ródenas
 *
 * NodeForIA is a fork originally based on ThingsBoard Community Edition 4.3.1.
 * NodeForIA-specific modifications are maintained by Diego López Ródenas.
 * Original upstream copyright and license notices remain applicable.
 * NodeForIA modifications are distributed under the Apache License, Version 2.0.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * Copyright © 2016-2026 The Thingsboard Authors
 */
// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.RequestMsg;
import tech.nodeforia.server.gen.edge.v1.ResponseMsg;
import tech.nodeforia.server.service.edge.EdgeContextComponent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.BiConsumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class EdgeGrpcSessionSectionFilterTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000131"));
    private static final EdgeId CURRENT_EDGE_ID = new EdgeId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000131"));
    private static final SectionId EDGE_SECTION_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000131"));

    @Mock
    private EdgeContextComponent edgeCtx;
    @Mock
    private tech.nodeforia.server.dao.edge.EdgeService edgeService;

    private ScheduledExecutorService executor;
    private TestEdgeGrpcSession session;

    @BeforeEach
    void setUp() throws Exception {
        executor = Executors.newSingleThreadScheduledExecutor();
        session = new TestEdgeGrpcSession(edgeCtx, executor);
        setPrivateField(session, "tenantId", TENANT_ID);
        Edge edge = new Edge(CURRENT_EDGE_ID);
        edge.setSectionId(EDGE_SECTION_ID);
        edge.setTenantId(TENANT_ID);
        setPrivateField(session, "edge", edge);
    }

    @Test
    void generalSync_keepsDestructiveEventEvenWhenUnrelated() throws Exception {
        UUID unrelatedEntity = UUID.fromString("dddddddd-0000-0000-0000-000000000131");
        EdgeEvent destructive = edgeEvent(unrelatedEntity, EdgeEventType.DEVICE, EdgeEventActionType.DELETED);

        @SuppressWarnings("unchecked")
        List<EdgeEvent> filtered = (List<EdgeEvent>) invokePrivate(session, "filterGeneralSyncPageEvents", List.of(destructive));

        assertThat(filtered).containsExactly(destructive);
    }

    @Test
    void generalSync_filtersOutUnrelatedNonDestructiveEvent() throws Exception {
        UUID unrelatedEntity = UUID.fromString("dddddddd-0000-0000-0000-000000000132");
        EdgeEvent event = edgeEvent(unrelatedEntity, EdgeEventType.DEVICE, EdgeEventActionType.UPDATED);
        given(edgeCtx.getEdgeService()).willReturn(edgeService);
        given(edgeService.findAllRelatedEdgeIds(eq(TENANT_ID), any())).willReturn(List.of());

        @SuppressWarnings("unchecked")
        List<EdgeEvent> filtered = (List<EdgeEvent>) invokePrivate(session, "filterGeneralSyncPageEvents", List.of(event));

        assertThat(filtered).isEmpty();
    }

    @Test
    void generalSync_keepsRelatedNonDestructiveEvent() throws Exception {
        UUID relatedEntity = UUID.fromString("dddddddd-0000-0000-0000-000000000133");
        EdgeEvent event = edgeEvent(relatedEntity, EdgeEventType.DEVICE, EdgeEventActionType.UPDATED);
        given(edgeCtx.getEdgeService()).willReturn(edgeService);
        given(edgeService.findAllRelatedEdgeIds(eq(TENANT_ID), any())).willReturn(List.of(CURRENT_EDGE_ID));

        @SuppressWarnings("unchecked")
        List<EdgeEvent> filtered = (List<EdgeEvent>) invokePrivate(session, "filterGeneralSyncPageEvents", List.of(event));

        assertThat(filtered).containsExactly(event);
    }

    private static EdgeEvent edgeEvent(UUID entityId, EdgeEventType type, EdgeEventActionType action) {
        EdgeEvent event = new EdgeEvent();
        event.setEntityId(entityId);
        event.setType(type);
        event.setAction(action);
        return event;
    }

    private static Object invokePrivate(Object target, String methodName, Object argument) throws Exception {
        Method method = EdgeGrpcSession.class.getDeclaredMethod(methodName, List.class);
        method.setAccessible(true);
        return method.invoke(target, argument);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = EdgeGrpcSession.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static final class TestEdgeGrpcSession extends EdgeGrpcSession {

        private TestEdgeGrpcSession(EdgeContextComponent ctx, ScheduledExecutorService executorService) {
            super(ctx, new NopResponseObserver(),
                    (BiConsumer<EdgeId, EdgeGrpcSession>) (id, session) -> {
                    },
                    (BiConsumer<Edge, UUID>) (edge, sessionId) -> {
                    },
                    executorService,
                    1024 * 1024,
                    1024);
        }

        @Override
        protected ListenableFuture<Boolean> migrateEdgeEvents() {
            return Futures.immediateFuture(Boolean.FALSE);
        }
    }

    private static final class NopResponseObserver implements StreamObserver<ResponseMsg> {
        @Override
        public void onNext(ResponseMsg value) {
        }

        @Override
        public void onError(Throwable t) {
        }

        @Override
        public void onCompleted() {
        }
    }
}
