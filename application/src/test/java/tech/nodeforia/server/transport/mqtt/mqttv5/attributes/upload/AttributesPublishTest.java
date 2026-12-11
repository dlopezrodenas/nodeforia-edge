// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.mqtt.mqttv5.attributes.upload;

import org.junit.Before;
import org.junit.Test;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.transport.mqtt.MqttTestConfigProperties;
import tech.nodeforia.server.transport.mqtt.mqttv5.attributes.AbstractAttributesMqttV5Test;

@DaoSqlTest
public class AttributesPublishTest extends AbstractAttributesMqttV5Test {
    @Before
    public void beforeTest() throws Exception {
        MqttTestConfigProperties configProperties = MqttTestConfigProperties.builder()
                .deviceName("Test Post Attributes device")
                .build();
        processBeforeTest(configProperties);
    }

    @Test
    public void testMqttV5AttributePublishTest() throws Exception {
        processAttributesPublishTest();
    }
}
