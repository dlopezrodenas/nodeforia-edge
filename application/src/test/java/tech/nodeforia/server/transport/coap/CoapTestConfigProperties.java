// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.coap;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.CoapDeviceType;
import tech.nodeforia.server.common.data.DeviceProfileProvisionType;
import tech.nodeforia.server.common.data.TransportPayloadType;

@Data
@Builder
public class CoapTestConfigProperties {

    String deviceName;

    CoapDeviceType coapDeviceType;

    TransportPayloadType transportPayloadType;

    String telemetryTopicFilter;
    String attributesTopicFilter;

    String telemetryProtoSchema;
    String attributesProtoSchema;
    String rpcResponseProtoSchema;
    String rpcRequestProtoSchema;

    DeviceProfileProvisionType provisionType;
    String provisionKey;
    String provisionSecret;

}
