// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.mqtt.mqttv3.rpc;

import io.netty.handler.codec.mqtt.MqttQoS;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.TransportPayloadType;
import tech.nodeforia.server.common.data.tenant.profile.DefaultTenantProfileConfiguration;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.transport.mqtt.AbstractMqttIntegrationTest;
import tech.nodeforia.server.transport.mqtt.MqttTestConfigProperties;
import tech.nodeforia.server.transport.mqtt.limits.GatewaySessionLimits;
import tech.nodeforia.server.transport.mqtt.limits.SessionLimits;
import tech.nodeforia.server.transport.mqtt.mqttv3.MqttTestCallback;
import tech.nodeforia.server.transport.mqtt.mqttv3.MqttTestClient;
import tech.nodeforia.server.transport.mqtt.mqttv3.MqttTestSubscribeOnTopicCallback;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tech.nodeforia.server.common.data.device.profile.MqttTopics.DEVICE_RPC_REQUESTS_TOPIC;
import static tech.nodeforia.server.common.data.device.profile.MqttTopics.DEVICE_RPC_RESPONSE_SUB_TOPIC;
import static tech.nodeforia.server.common.data.device.profile.MqttTopics.DEVICE_RPC_RESPONSE_TOPIC;

@DaoSqlTest
public class MqttClientSideRpcIntegrationTest extends AbstractMqttIntegrationTest {

    @Value("${transport.mqtt.netty.max_payload_size}")
    private Integer maxPayloadSize;

    @Value("${transport.mqtt.msg_queue_size_per_device_limit}")
    private int maxInflightMessages;

    @Test
    public void getSessionLimitsRpcForDeviceTest() throws Exception {
        loginSysAdmin();
        TenantProfile tenantProfile = doGet("/api/tenantProfile/" + tenantProfileId, TenantProfile.class);
        DefaultTenantProfileConfiguration profileConfiguration = tenantProfile.getDefaultProfileConfiguration();

        profileConfiguration.setTransportDeviceMsgRateLimit("20:600");
        profileConfiguration.setTransportDeviceTelemetryMsgRateLimit("10:600");
        profileConfiguration.setTransportDeviceTelemetryDataPointsRateLimit("40:600");

        doPost("/api/tenantProfile", tenantProfile);

        var expectedLimits = new SessionLimits();
        var deviceLimits = new SessionLimits.SessionRateLimits(profileConfiguration.getTransportDeviceMsgRateLimit(),
                profileConfiguration.getTransportDeviceTelemetryMsgRateLimit(),
                profileConfiguration.getTransportDeviceTelemetryDataPointsRateLimit());
        expectedLimits.setRateLimits(deviceLimits);
        expectedLimits.setMaxPayloadSize(maxPayloadSize);
        expectedLimits.setMaxInflightMessages(maxInflightMessages);

        MqttTestConfigProperties configProperties = MqttTestConfigProperties.builder()
                .deviceName("Test Get Service Configuration")
                .transportPayloadType(TransportPayloadType.JSON)
                .build();
        processBeforeTest(configProperties);

        MqttTestClient client = new MqttTestClient();
        client.connectAndWait(accessToken);

        MqttTestCallback callback = new MqttTestSubscribeOnTopicCallback(DEVICE_RPC_RESPONSE_TOPIC + "1");
        client.setCallback(callback);
        client.subscribeAndWait(DEVICE_RPC_RESPONSE_SUB_TOPIC, MqttQoS.AT_MOST_ONCE);

        client.publishAndWait(DEVICE_RPC_REQUESTS_TOPIC + "1", "{\"method\":\"getSessionLimits\",\"params\":{}}".getBytes());

        assertThat(callback.getSubscribeLatch().await(DEFAULT_WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS))
                .as("await callback").isTrue();

        var payload = callback.getPayloadBytes();
        SessionLimits actualLimits = JacksonUtil.fromBytes(payload, SessionLimits.class);
        assertEquals(expectedLimits, actualLimits);

        client.disconnect();
    }

    @Test
    public void getSessionLimitsRpcForGatewayTest() throws Exception {
        loginSysAdmin();
        TenantProfile tenantProfile = doGet("/api/tenantProfile/" + tenantProfileId, TenantProfile.class);
        DefaultTenantProfileConfiguration profileConfiguration = tenantProfile.getDefaultProfileConfiguration();

        profileConfiguration.setTransportGatewayMsgRateLimit("100:600");
        profileConfiguration.setTransportGatewayTelemetryMsgRateLimit("50:600");
        profileConfiguration.setTransportGatewayTelemetryDataPointsRateLimit("200:600");

        profileConfiguration.setTransportGatewayDeviceMsgRateLimit("20:600");
        profileConfiguration.setTransportGatewayDeviceTelemetryMsgRateLimit("10:600");
        profileConfiguration.setTransportGatewayDeviceTelemetryDataPointsRateLimit("40:600");

        doPost("/api/tenantProfile", tenantProfile);

        var expectedLimits = new GatewaySessionLimits();
        var gatewayLimits = new SessionLimits.SessionRateLimits(profileConfiguration.getTransportGatewayMsgRateLimit(),
                profileConfiguration.getTransportGatewayTelemetryMsgRateLimit(),
                profileConfiguration.getTransportGatewayTelemetryDataPointsRateLimit());
        var gatewayDeviceLimits = new SessionLimits.SessionRateLimits(profileConfiguration.getTransportGatewayDeviceMsgRateLimit(),
                profileConfiguration.getTransportGatewayDeviceTelemetryMsgRateLimit(),
                profileConfiguration.getTransportGatewayDeviceTelemetryDataPointsRateLimit());
        expectedLimits.setGatewayRateLimits(gatewayLimits);
        expectedLimits.setRateLimits(gatewayDeviceLimits);
        expectedLimits.setMaxPayloadSize(maxPayloadSize);
        expectedLimits.setMaxInflightMessages(maxInflightMessages);

        MqttTestConfigProperties configProperties = MqttTestConfigProperties.builder()
                .gatewayName("Test Get Service Configuration Gateway")
                .transportPayloadType(TransportPayloadType.JSON)
                .build();
        processBeforeTest(configProperties);

        MqttTestClient client = new MqttTestClient();
        client.connectAndWait(gatewayAccessToken);

        MqttTestCallback callback = new MqttTestSubscribeOnTopicCallback(DEVICE_RPC_RESPONSE_TOPIC + "1");
        client.setCallback(callback);
        client.subscribeAndWait(DEVICE_RPC_RESPONSE_SUB_TOPIC, MqttQoS.AT_MOST_ONCE);

        client.publishAndWait(DEVICE_RPC_REQUESTS_TOPIC + "1", "{\"method\":\"getSessionLimits\",\"params\":{}}".getBytes());

        assertTrue(callback.getSubscribeLatch().await(DEFAULT_WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS));

        var payload = callback.getPayloadBytes();
        SessionLimits actualLimits = JacksonUtil.fromBytes(payload, GatewaySessionLimits.class);
        assertEquals(expectedLimits, actualLimits);

        client.disconnect();
    }
}
