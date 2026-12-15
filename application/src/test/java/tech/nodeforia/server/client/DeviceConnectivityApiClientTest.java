// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.Test;
import org.thingsboard.client.model.Device;
import tech.nodeforia.server.dao.service.DaoSqlTest;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@DaoSqlTest
public class DeviceConnectivityApiClientTest extends AbstractApiClientTest {

    @Test
    public void testGetDevicePublishTelemetryCommands() throws Exception {
        Device device = new Device();
        device.setName(TEST_PREFIX + System.currentTimeMillis());
        device.setType("default");

        Device savedDevice = client.saveDevice(device, null, null, null, null);
        String token = client.getDeviceCredentialsByDeviceId(savedDevice.getId().getId().toString()).getCredentialsId();

        String deviceId = savedDevice.getId().getId().toString();

        JsonNode commands = client.getDevicePublishTelemetryCommands(deviceId);
        assertEquals("curl -v -X POST " + getBaseUrl() + "/api/v1/" + token
                + "/telemetry --header Content-Type:application/json --data \"{temperature:25}\"", commands.get("http").get("http").asText());
        assertFalse("MQTT is disabled in the application test profile", commands.has("mqtt"));
        assertFalse("CoAP is disabled in the application test profile", commands.has("coap"));
    }

    @Test
    public void testGetDevicePublishTelemetryCommands_nonExistentDevice() {
        String nonExistentId = UUID.randomUUID().toString();
        assertReturns404(() -> client.getDevicePublishTelemetryCommands(nonExistentId));
    }

}
