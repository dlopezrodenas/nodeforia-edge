// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.entityview;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.rule.engine.api.TimeseriesSaveRequest;
import tech.nodeforia.server.common.data.EntityView;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.EntityViewId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.kv.BasicTsKvEntry;
import tech.nodeforia.server.common.data.kv.DoubleDataEntry;
import tech.nodeforia.server.common.data.kv.TsKvEntry;
import tech.nodeforia.server.common.data.objects.AttributesEntityView;
import tech.nodeforia.server.common.data.objects.TelemetryEntityView;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.entityview.EntityViewService;
import tech.nodeforia.server.dao.timeseries.TimeseriesService;
import tech.nodeforia.server.service.telemetry.TelemetrySubscriptionService;

import java.util.List;
import java.util.UUID;

import static com.google.common.util.concurrent.Futures.immediateFuture;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class DefaultTbEntityViewServiceTest {

    final TenantId tenantId = TenantId.fromUUID(UUID.fromString("f09c8180-686c-11ef-9471-a71d33080e9c"));
    final EntityId entityId = DeviceId.fromString("782aaab0-c7a8-11ef-a668-79582e785d5f");

    @Mock
    EntityViewService entityViewService;
    @Mock
    AttributesService attributesService;
    @Mock
    TelemetrySubscriptionService tsSubService;
    @Mock
    TimeseriesService tsService;

    DefaultTbEntityViewService defaultTbEntityViewService;

    @BeforeEach
    void setup() {
        defaultTbEntityViewService = new DefaultTbEntityViewService(entityViewService, attributesService, tsSubService, tsService);
    }

    @Test
    void shouldNotSaveTimeseriesWhenCopyingLatestToEntityView() throws Exception {
        // GIVEN
        var entityView = new EntityView(new EntityViewId(UUID.randomUUID()));
        entityView.setTenantId(tenantId);
        entityView.setEntityId(entityId);
        entityView.setKeys(new TelemetryEntityView(List.of("temperature"), new AttributesEntityView()));

        List<TsKvEntry> latest = List.of(new BasicTsKvEntry(123L, new DoubleDataEntry("temperature", 22.3)));

        given(tsService.findAll(eq(tenantId), eq(entityId), anyList())).willReturn(immediateFuture(latest));

        // WHEN
        defaultTbEntityViewService.updateEntityViewAttributes(tenantId, entityView, null, null);

        // THEN
        var captor = ArgumentCaptor.forClass(TimeseriesSaveRequest.class);
        then(tsSubService).should().saveTimeseries(captor.capture());

        var expectedCopyLatestRequest = TimeseriesSaveRequest.builder()
                .tenantId(tenantId)
                .entityId(entityView.getId())
                .entries(latest)
                .ttl(0L)
                .strategy(TimeseriesSaveRequest.Strategy.LATEST_AND_WS)
                .build();

        var actualCopyLatestRequest = captor.getValue();

        assertThat(actualCopyLatestRequest)
                .usingRecursiveComparison()
                .ignoringFields("callback")
                .isEqualTo(expectedCopyLatestRequest);
    }

}
