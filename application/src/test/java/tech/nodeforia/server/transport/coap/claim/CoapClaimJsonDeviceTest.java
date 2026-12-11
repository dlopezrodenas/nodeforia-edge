// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.coap.claim;

import lombok.extern.slf4j.Slf4j;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import tech.nodeforia.server.common.data.CoapDeviceType;
import tech.nodeforia.server.common.data.TransportPayloadType;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.transport.coap.CoapTestConfigProperties;

@Slf4j
@DaoSqlTest
public class CoapClaimJsonDeviceTest extends CoapClaimDeviceTest {
    
    @Before
    public void beforeTest() throws Exception {
        CoapTestConfigProperties configProperties = CoapTestConfigProperties.builder()
                .deviceName("Test Claim device Json")
                .coapDeviceType(CoapDeviceType.DEFAULT)
                .transportPayloadType(TransportPayloadType.JSON)
                .build();
        processBeforeTest(configProperties);
    }

    @After
    public void afterTest() throws Exception {
        super.afterTest();
    }

    @Test
    public void testClaimingDevice() throws Exception {
        super.testClaimingDevice();
    }

    @Test
    public void testClaimingDeviceWithoutSecretAndDuration() throws Exception {
        super.testClaimingDeviceWithoutSecretAndDuration();
    }
}
