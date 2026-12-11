// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.mqtt.azure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.annotations.VisibleForTesting;
import io.netty.handler.codec.mqtt.MqttVersion;
import tech.nodeforia.common.util.AzureIotHubUtil;
import tech.nodeforia.mqtt.MqttClient;
import tech.nodeforia.mqtt.MqttClientConfig;
import tech.nodeforia.rule.engine.api.RuleNode;
import tech.nodeforia.rule.engine.api.TbContext;
import tech.nodeforia.rule.engine.api.TbNodeConfiguration;
import tech.nodeforia.rule.engine.api.TbNodeException;
import tech.nodeforia.rule.engine.api.util.TbNodeUtils;
import tech.nodeforia.rule.engine.credentials.CertPemCredentials;
import tech.nodeforia.rule.engine.credentials.ClientCredentials;
import tech.nodeforia.rule.engine.credentials.CredentialsType;
import tech.nodeforia.rule.engine.mqtt.TbMqttNode;
import tech.nodeforia.rule.engine.mqtt.TbMqttNodeConfiguration;
import tech.nodeforia.server.common.data.plugin.ComponentClusteringMode;
import tech.nodeforia.server.common.data.plugin.ComponentType;
import tech.nodeforia.server.common.data.util.TbPair;

import java.time.Clock;

@RuleNode(
        type = ComponentType.EXTERNAL,
        name = "azure iot hub",
        configClazz = TbAzureIotHubNodeConfiguration.class,
        version = 1,
        clusteringMode = ComponentClusteringMode.SINGLETON,
        nodeDescription = "Publish messages to the Azure IoT Hub",
        nodeDetails = "Will publish message payload to the Azure IoT Hub with QoS <b>AT_LEAST_ONCE</b>.",
        configDirective = "tbExternalNodeAzureIotHubConfig",
        docUrl = "https://thingsboard.io/docs/user-guide/rule-engine-2-0/nodes/external/azure-iot-hub/"
)
public class TbAzureIotHubNode extends TbMqttNode {

    private Clock clock = Clock.systemUTC();

    @Override
    public void init(TbContext ctx, TbNodeConfiguration configuration) throws TbNodeException {
        super.init(ctx);
        this.mqttNodeConfiguration = TbNodeUtils.convert(configuration, TbMqttNodeConfiguration.class);
        try {
            mqttNodeConfiguration.setPort(8883);
            mqttNodeConfiguration.setCleanSession(true);
            ClientCredentials credentials = mqttNodeConfiguration.getCredentials();
            if (CredentialsType.CERT_PEM == credentials.getType()) {
                CertPemCredentials pemCredentials = (CertPemCredentials) credentials;
                if (pemCredentials.getCaCert() == null || pemCredentials.getCaCert().isEmpty()) {
                    pemCredentials.setCaCert(AzureIotHubUtil.getDefaultCaCert());
                }
            }
            this.mqttClient = initAzureClient(ctx);
        } catch (Exception e) {
            throw new TbNodeException(e);
        }
    }

    protected void prepareMqttClientConfig(MqttClientConfig config) {
        config.setUsername(AzureIotHubUtil.buildUsername(mqttNodeConfiguration.getHost(), config.getClientId()));
        ClientCredentials credentials = mqttNodeConfiguration.getCredentials();
        if (CredentialsType.SAS == credentials.getType()) {
            config.setPassword(AzureIotHubUtil.buildSasToken(mqttNodeConfiguration.getHost(), ((AzureIotHubSasCredentials) credentials).getSasKey(), clock));
        }
    }

    MqttClient initAzureClient(TbContext ctx) throws Exception {
        return initClient(ctx);
    }

    @VisibleForTesting
    void setClock(Clock clock) {
        this.clock = clock;
    }

    @Override
    public TbPair<Boolean, JsonNode> upgrade(int fromVersion, JsonNode oldConfiguration) throws TbNodeException {
        boolean hasChanges = false;
        switch (fromVersion) {
            case 0:
                String protocolVersion = "protocolVersion";
                if (!oldConfiguration.has(protocolVersion)) {
                    hasChanges = true;
                    ((ObjectNode) oldConfiguration).put(protocolVersion, MqttVersion.MQTT_3_1_1.name());
                }
                break;
            default:
                break;
        }
        return new TbPair<>(hasChanges, oldConfiguration);
    }

}
