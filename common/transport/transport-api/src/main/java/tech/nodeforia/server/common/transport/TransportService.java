// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport;

import tech.nodeforia.server.common.data.DeviceProfile;
import tech.nodeforia.server.common.data.DeviceTransportType;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.plugin.ComponentLifecycleEvent;
import tech.nodeforia.server.common.data.rpc.RpcStatus;
import tech.nodeforia.server.common.msg.TbMsgMetaData;
import tech.nodeforia.server.common.transport.auth.GetOrCreateDeviceFromGatewayResponse;
import tech.nodeforia.server.common.transport.auth.ValidateDeviceCredentialsResponse;
import tech.nodeforia.server.common.transport.service.SessionMetaData;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.gen.transport.TransportProtos.ClaimDeviceMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetAttributeRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetDeviceCredentialsRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetDeviceCredentialsResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetDeviceRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetDeviceResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetEntityProfileRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetEntityProfileResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetOrCreateDeviceFromGatewayRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetOtaPackageRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetOtaPackageResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetResourceRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetResourceResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetSnmpDevicesRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.GetSnmpDevicesResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.LwM2MRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.LwM2MResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.PostAttributeMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.PostTelemetryMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ProvisionDeviceRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ProvisionDeviceResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.SessionEventMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.SessionInfoProto;
import tech.nodeforia.server.gen.transport.TransportProtos.SubscribeToAttributeUpdatesMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.SubscribeToRPCMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.SubscriptionInfoProto;
import tech.nodeforia.server.gen.transport.TransportProtos.ToDeviceRpcRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToDeviceRpcResponseMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToServerRpcRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.TransportToDeviceActorMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ValidateBasicMqttCredRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ValidateDeviceLwM2MCredentialsRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ValidateDeviceTokenRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ValidateDeviceX509CertRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ValidateOrCreateDeviceX509CertRequestMsg;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

public interface TransportService {

    GetEntityProfileResponseMsg getEntityProfile(GetEntityProfileRequestMsg msg);

    List<TransportProtos.GetQueueRoutingInfoResponseMsg> getQueueRoutingInfo(TransportProtos.GetAllQueueRoutingInfoRequestMsg msg);

    GetResourceResponseMsg getResource(GetResourceRequestMsg msg);

    GetSnmpDevicesResponseMsg getSnmpDevicesIds(GetSnmpDevicesRequestMsg requestMsg);

    GetDeviceResponseMsg getDevice(GetDeviceRequestMsg requestMsg);

    GetDeviceCredentialsResponseMsg getDeviceCredentials(GetDeviceCredentialsRequestMsg requestMsg);

    void process(DeviceTransportType transportType, ValidateDeviceTokenRequestMsg msg,
                 TransportServiceCallback<ValidateDeviceCredentialsResponse> callback);

    void process(DeviceTransportType transportType, ValidateBasicMqttCredRequestMsg msg,
                 TransportServiceCallback<ValidateDeviceCredentialsResponse> callback);

    void process(DeviceTransportType transportType, ValidateDeviceX509CertRequestMsg msg,
                 TransportServiceCallback<ValidateDeviceCredentialsResponse> callback);

    void process(DeviceTransportType transportType, ValidateOrCreateDeviceX509CertRequestMsg msg,
                 TransportServiceCallback<ValidateDeviceCredentialsResponse> callback);

    void process(ValidateDeviceLwM2MCredentialsRequestMsg msg,
                 TransportServiceCallback<ValidateDeviceCredentialsResponse> callback);

    void process(TenantId tenantId, GetOrCreateDeviceFromGatewayRequestMsg msg,
                 TransportServiceCallback<GetOrCreateDeviceFromGatewayResponse> callback);

    void process(ProvisionDeviceRequestMsg msg,
                 TransportServiceCallback<ProvisionDeviceResponseMsg> callback);

    void onProfileUpdate(DeviceProfile deviceProfile);

    void process(LwM2MRequestMsg msg,
                 TransportServiceCallback<LwM2MResponseMsg> callback);

    void process(SessionInfoProto sessionInfo, SessionEventMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, PostTelemetryMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, PostTelemetryMsg msg, TbMsgMetaData md, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, PostAttributeMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, PostAttributeMsg msg, TbMsgMetaData md, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, GetAttributeRequestMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, SubscribeToAttributeUpdatesMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, SubscribeToRPCMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, ToDeviceRpcResponseMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, ToServerRpcRequestMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, ToDeviceRpcRequestMsg msg, RpcStatus rpcStatus, boolean reportActivity, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, ToDeviceRpcRequestMsg msg, RpcStatus rpcStatus, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, SubscriptionInfoProto msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfo, ClaimDeviceMsg msg, TransportServiceCallback<Void> callback);

    void process(TransportToDeviceActorMsg msg, TransportServiceCallback<Void> callback);

    void process(SessionInfoProto sessionInfoProto, GetOtaPackageRequestMsg msg, TransportServiceCallback<GetOtaPackageResponseMsg> callback);

    SessionMetaData registerAsyncSession(SessionInfoProto sessionInfo, SessionMsgListener listener);

    SessionMetaData registerSyncSession(SessionInfoProto sessionInfo, SessionMsgListener listener, long timeout);

    void recordActivity(SessionInfoProto sessionInfo);

    void lifecycleEvent(TenantId tenantId, DeviceId deviceId, ComponentLifecycleEvent eventType, boolean success, Throwable error);

    void errorEvent(TenantId tenantId, DeviceId deviceId, String method, Throwable error);

    void deregisterSession(SessionInfoProto sessionInfo);

    void log(SessionInfoProto sessionInfo, String msg);

    void notifyAboutUplink(SessionInfoProto sessionInfo, TransportProtos.UplinkNotificationMsg build, TransportServiceCallback<Void> empty);

    ExecutorService getCallbackExecutor();

    boolean hasSession(SessionInfoProto sessionInfo);

    void createGaugeStats(String statsName, AtomicInteger number, String... tags);

}
