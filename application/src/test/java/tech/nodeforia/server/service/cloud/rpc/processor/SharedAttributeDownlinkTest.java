// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tech.nodeforia.server.common.data.DataConstants;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.edge.EdgeSettings;
import tech.nodeforia.server.controller.AbstractControllerTest;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EntityDataProto;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.service.cloud.DownlinkMessageService;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DaoSqlTest
public class SharedAttributeDownlinkTest extends AbstractControllerTest {

    private static final String ATTRIBUTE_KEY = "umbralAlarma";

    @Autowired
    private DownlinkMessageService downlinkMessageService;

    @Test
    public void persistsSharedAttributeWhenTheNewDownlinkArrives() throws Exception {
        loginTenantAdmin();
        Device device = createDevice("Shared attribute downlink fixture");
        long firstUpdateTs = System.currentTimeMillis() - 1_000;

        applyDownlink(device, 1, firstUpdateTs, 30);
        assertSharedAttribute(device, 30);

        // The second message represents the first delivery after the link recovers.
        applyDownlink(device, 2, firstUpdateTs + 1, 35);
        assertSharedAttribute(device, 35);

        // A delayed replay from before the cut must not restore the old value.
        applyDownlink(device, 1, firstUpdateTs, 30);
        assertSharedAttribute(device, 35);
    }

    private void applyDownlink(Device device, int messageId, long ts, long value) throws Exception {
        DownlinkMsg message = DownlinkMsg.newBuilder()
                .setDownlinkMsgId(messageId)
                .addEntityData(EntityDataProto.newBuilder()
                        .setEntityIdMSB(device.getUuidId().getMostSignificantBits())
                        .setEntityIdLSB(device.getUuidId().getLeastSignificantBits())
                        .setEntityType(device.getId().getEntityType().name())
                        .setPostAttributeScope(DataConstants.SHARED_SCOPE)
                        .setAttributeTs(ts)
                        .setAttributesUpdatedMsg(TransportProtos.PostAttributeMsg.newBuilder()
                                .addKv(TransportProtos.KeyValueProto.newBuilder()
                                        .setKey(ATTRIBUTE_KEY)
                                        .setType(TransportProtos.KeyValueType.LONG_V)
                                        .setLongV(value))))
                .build();
        downlinkMessageService.processDownlinkMsg(tenantId, device.getCustomerId(), message, new EdgeSettings())
                .get(10, TimeUnit.SECONDS);
    }

    private void assertSharedAttribute(Device device, long expectedValue) throws Exception {
        String path = "/api/plugins/telemetry/DEVICE/" + device.getUuidId()
                + "/values/attributes/SHARED_SCOPE?keys=" + ATTRIBUTE_KEY;
        List<JsonNode> attributes = doGetAsyncTyped(path, new TypeReference<>() {});
        assertThat(attributes).singleElement().satisfies(attribute -> {
            assertThat(attribute.path("key").asText()).isEqualTo(ATTRIBUTE_KEY);
            assertThat(attribute.path("value").isIntegralNumber()).isTrue();
            assertThat(attribute.path("value").longValue()).isEqualTo(expectedValue);
        });
    }
}
