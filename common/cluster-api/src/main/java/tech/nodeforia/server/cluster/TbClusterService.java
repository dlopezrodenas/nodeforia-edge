// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cluster;

import tech.nodeforia.server.common.data.ApiUsageState;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.DeviceProfile;
import tech.nodeforia.server.common.data.TbResourceInfo;
import tech.nodeforia.server.common.data.Tenant;
import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.cf.CalculatedField;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.EdgeId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.plugin.ComponentLifecycleEvent;
import tech.nodeforia.server.common.data.relation.EntityRelation;
import tech.nodeforia.server.common.msg.TbMsg;
import tech.nodeforia.server.common.msg.ToDeviceActorNotificationMsg;
import tech.nodeforia.server.common.msg.edge.EdgeEventUpdateMsg;
import tech.nodeforia.server.common.msg.edge.EdgeHighPriorityMsg;
import tech.nodeforia.server.common.msg.edge.FromEdgeSyncResponse;
import tech.nodeforia.server.common.msg.edge.ToEdgeSyncRequest;
import tech.nodeforia.server.common.msg.plugin.ComponentLifecycleMsg;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.common.msg.rpc.FromDeviceRpcResponse;
import tech.nodeforia.server.gen.transport.TransportProtos.RestApiCallResponseMsgProto;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToRuleEngineMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToTransportMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToVersionControlServiceMsg;
import tech.nodeforia.server.queue.TbQueueCallback;
import tech.nodeforia.server.queue.TbQueueClusterService;

import java.util.UUID;

public interface TbClusterService extends TbQueueClusterService {

    void pushMsgToCore(TopicPartitionInfo tpi, UUID msgKey, ToCoreMsg msg, TbQueueCallback callback);

    void pushMsgToCore(TenantId tenantId, EntityId entityId, ToCoreMsg msg, TbQueueCallback callback);

    void pushMsgToCore(ToDeviceActorNotificationMsg msg, TbQueueCallback callback);

    void broadcastToCore(ToCoreNotificationMsg msg);

    void broadcastToCalculatedFields(ToCalculatedFieldNotificationMsg build, TbQueueCallback callback);

    void pushMsgToVersionControl(TenantId tenantId, ToVersionControlServiceMsg msg, TbQueueCallback callback);

    void pushNotificationToCore(String targetServiceId, FromDeviceRpcResponse response, TbQueueCallback callback);

    void pushNotificationToCore(String targetServiceId, RestApiCallResponseMsgProto msg, TbQueueCallback callback);

    void pushMsgToRuleEngine(TopicPartitionInfo tpi, UUID msgId, ToRuleEngineMsg msg, TbQueueCallback callback);

    void pushMsgToRuleEngine(TenantId tenantId, EntityId entityId, TbMsg msg, TbQueueCallback callback);

    void pushMsgToRuleEngine(TenantId tenantId, EntityId entityId, TbMsg msg, boolean useQueueFromTbMsg, TbQueueCallback callback);

    void pushNotificationToRuleEngine(String targetServiceId, FromDeviceRpcResponse response, TbQueueCallback callback);

    void pushNotificationToTransport(String targetServiceId, ToTransportMsg response, TbQueueCallback callback);

    void pushMsgToCalculatedFields(TenantId tenantId, EntityId entityId, ToCalculatedFieldMsg msg, TbQueueCallback callback);

    void pushMsgToCalculatedFields(TopicPartitionInfo tpi, UUID msgId, ToCalculatedFieldMsg msg, TbQueueCallback callback);

    void broadcastEntityStateChangeEvent(TenantId tenantId, EntityId entityId, ComponentLifecycleEvent state);

    void broadcast(ComponentLifecycleMsg componentLifecycleMsg);

    void onDeviceProfileChange(DeviceProfile deviceProfile, DeviceProfile oldDeviceProfile, TbQueueCallback callback);

    void onDeviceProfileDelete(DeviceProfile deviceProfile, TbQueueCallback callback);

    void onTenantProfileChange(TenantProfile tenantProfile, TbQueueCallback callback);

    void onTenantProfileDelete(TenantProfile tenantProfile, TbQueueCallback callback);

    void onTenantChange(Tenant tenant, TbQueueCallback callback);

    void onTenantDelete(Tenant tenant, TbQueueCallback callback);

    void onApiStateChange(ApiUsageState apiUsageState, TbQueueCallback callback);

    void onDeviceUpdated(Device device, Device old);

    void onDeviceDeleted(TenantId tenantId, Device device, TbQueueCallback callback);

    void onDeviceAssignedToTenant(TenantId oldTenantId, Device device);

    void onAssetUpdated(Asset asset, Asset old);

    void onAssetDeleted(TenantId tenantId, Asset asset, TbQueueCallback callback);

    void onResourceChange(TbResourceInfo resource, TbQueueCallback callback);

    void onResourceDeleted(TbResourceInfo resource, TbQueueCallback callback);

    void onEdgeHighPriorityMsg(EdgeHighPriorityMsg msg);

    void onEdgeEventUpdate(EdgeEventUpdateMsg msg);

    void onEdgeStateChangeEvent(ComponentLifecycleMsg msg);

    void pushEdgeSyncRequestToEdge(ToEdgeSyncRequest request);

    void pushEdgeSyncResponseToCore(FromEdgeSyncResponse response, String requestServiceId);

    void pushMsgToEdge(TenantId tenantId, EntityId entityId, ToEdgeMsg msg, TbQueueCallback callback);

    void sendNotificationMsgToEdge(TenantId tenantId, EdgeId edgeId, EntityId entityId, String body, EdgeEventType type, EdgeEventActionType action, EdgeId sourceEdgeId);

    void sendNotificationMsgToCloud(TenantId tenantId, EntityId entityId, String entityBody, CloudEventType cloudEventType, EdgeEventActionType cloudEventAction);

    void onCustomerUpdated(Customer customer, Customer oldCustomer);

    void onCalculatedFieldUpdated(CalculatedField calculatedField, CalculatedField oldCalculatedField, TbQueueCallback callback);

    void onCalculatedFieldDeleted(CalculatedField calculatedField, TbQueueCallback callback);

    void onRelationUpdated(TenantId tenantId, EntityRelation entityRelation, TbQueueCallback callback);

    void onRelationDeleted(TenantId tenantId, EntityRelation entityRelation, TbQueueCallback callback);

}
