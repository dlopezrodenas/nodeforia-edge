// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.mqtt.mqttv5.claim;

import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.common.data.ClaimRequest;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.dao.device.claim.ClaimResponse;
import tech.nodeforia.server.dao.device.claim.ClaimResult;
import tech.nodeforia.server.transport.mqtt.mqttv5.AbstractMqttV5Test;
import tech.nodeforia.server.transport.mqtt.mqttv5.MqttV5TestClient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static tech.nodeforia.server.common.data.device.profile.MqttTopics.DEVICE_CLAIM_TOPIC;

@Slf4j
public abstract class AbstractMqttV5ClaimTest extends AbstractMqttV5Test {

    protected void processTestClaimingDevice() throws Exception {
        MqttV5TestClient client = new MqttV5TestClient();
        client.connectAndWait(accessToken);
        byte[] payloadBytes;
        byte[] failurePayloadBytes;
        payloadBytes = "{\"secretKey\":\"value\", \"durationMs\":60000}".getBytes();
        failurePayloadBytes = "{\"secretKey\":\"value\", \"durationMs\":1}".getBytes();
        validateClaimResponse(client, payloadBytes, failurePayloadBytes);
    }

    protected void validateClaimResponse(MqttV5TestClient client, byte[] payloadBytes, byte[] failurePayloadBytes) throws Exception {
        client.publishAndWait(DEVICE_CLAIM_TOPIC, failurePayloadBytes);
        awaitForClaimingInfoToBeRegistered(savedDevice.getId());

        loginCustomerUser();
        ClaimRequest claimRequest = new ClaimRequest("value");

        ClaimResponse claimResponse = doExecuteWithRetriesAndInterval(
                () -> doPostClaimAsync("/api/customer/device/" + savedDevice.getName() + "/claim", claimRequest, ClaimResponse.class, status().isBadRequest()),
                20,
                100
        );

        assertEquals(claimResponse, ClaimResponse.FAILURE);

        client.publishAndWait(DEVICE_CLAIM_TOPIC, payloadBytes);
        client.disconnect();
        awaitForClaimingInfoToBeRegistered(savedDevice.getId());

        ClaimResult claimResult = doExecuteWithRetriesAndInterval(
                () -> doPostClaimAsync("/api/customer/device/" + savedDevice.getName() + "/claim", claimRequest, ClaimResult.class, status().isOk()),
                20,
                100
        );
        assertEquals(claimResult.getResponse(), ClaimResponse.SUCCESS);
        Device claimedDevice = claimResult.getDevice();
        assertNotNull(claimedDevice);
        assertNotNull(claimedDevice.getCustomerId());
        assertEquals(customerId, claimedDevice.getCustomerId());

        claimResponse = doPostClaimAsync("/api/customer/device/" + savedDevice.getName() + "/claim", claimRequest, ClaimResponse.class, status().isBadRequest());
        assertEquals(claimResponse, ClaimResponse.CLAIMED);
    }

}
