// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport;

import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.DeviceProfile;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.gen.transport.TransportProtos.AttributeUpdateNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetAttributeResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.SessionCloseNotificationProto;
import tech.nodeforia.server.gen.transport.TransportProtos.ToDeviceRpcRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToServerRpcResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToTransportUpdateCredentialsProto;
import tech.nodeforia.server.gen.transport.TransportProtos.UplinkNotificationMsg;

import java.util.Optional;
import java.util.UUID;

public interface SessionMsgListener {

    void onGetAttributesResponse(GetAttributeResponseMsg getAttributesResponse);

    void onAttributeUpdate(UUID sessionId, AttributeUpdateNotificationMsg attributeUpdateNotification);

    void onRemoteSessionCloseCommand(UUID sessionId, SessionCloseNotificationProto sessionCloseNotification);

    void onToDeviceRpcRequest(UUID sessionId, ToDeviceRpcRequestMsg toDeviceRequest);

    void onToServerRpcResponse(ToServerRpcResponseMsg toServerResponse);

    void onDeviceDeleted(DeviceId deviceId);

    default void onUplinkNotification(UplinkNotificationMsg notificationMsg){};

    default void onToTransportUpdateCredentials(ToTransportUpdateCredentialsProto toTransportUpdateCredentials){}

    default void onDeviceProfileUpdate(TransportProtos.SessionInfoProto newSessionInfo, DeviceProfile deviceProfile) {}

    default void onDeviceUpdate(TransportProtos.SessionInfoProto sessionInfo, Device device,
                                Optional<DeviceProfile> deviceProfileOpt) {}

    default void onResourceUpdate(TransportProtos.ResourceUpdateMsg resourceUpdateMsgOpt) {}

    default void onResourceDelete(TransportProtos.ResourceDeleteMsg resourceUpdateMsgOpt) {}
}
