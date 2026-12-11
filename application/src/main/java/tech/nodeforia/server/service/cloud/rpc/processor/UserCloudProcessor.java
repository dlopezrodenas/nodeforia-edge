// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc.processor;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.pat.ApiKey;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.msg.TbMsgType;
import tech.nodeforia.server.common.data.security.UserCredentials;
import tech.nodeforia.server.common.msg.TbMsgMetaData;
import tech.nodeforia.server.gen.edge.v1.ApiKeyUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.gen.edge.v1.UserCredentialsUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UserUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UserUpdateMsg.Builder;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.edge.rpc.processor.user.BaseUserProcessor;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
@TbCoreComponent
public class UserCloudProcessor extends BaseUserProcessor {

    public ListenableFuture<Void> processUserMsgFromCloud(TenantId tenantId, UserUpdateMsg userUpdateMsg) {
        UserId userId = new UserId(new UUID(userUpdateMsg.getIdMSB(), userUpdateMsg.getIdLSB()));
        try {
            cloudSynchronizationManager.getSync().set(true);
            return switch (userUpdateMsg.getMsgType()) {
                case ENTITY_CREATED_RPC_MESSAGE, ENTITY_UPDATED_RPC_MESSAGE -> {
                    processUserMsgFromCloud(tenantId, userId, userUpdateMsg);
                    yield requestForAdditionalData(tenantId, userId);
                }
                case ENTITY_DELETED_RPC_MESSAGE -> {
                    deleteUserAndPushEntityDeletedEventToRuleEngine(tenantId, userId);
                    yield Futures.immediateFuture(null);
                }
                default -> handleUnsupportedMsgType(userUpdateMsg.getMsgType());
            };
        } finally {
            cloudSynchronizationManager.getSync().remove();
        }
    }

    private void processUserMsgFromCloud(TenantId tenantId, UserId userId, UserUpdateMsg userUpdateMsg) {
        Pair<Boolean, Boolean> resultPair = super.saveOrUpdateUser(tenantId, userId, userUpdateMsg);
        boolean isCreated = resultPair.getFirst();
        if (isCreated) {
            pushUserCreatedEventToRuleEngine(tenantId, userId);
        }

        boolean userEmailUpdated = resultPair.getSecond();
        if (userEmailUpdated) {
            cloudEventService.saveCloudEventAsync(tenantId, CloudEventType.USER, EdgeEventActionType.UPDATED, userId, null);
        }
    }

    private void pushUserCreatedEventToRuleEngine(TenantId tenantId, UserId userId) {
        try {
            User user = edgeCtx.getUserService().findUserById(tenantId, userId);
            if (user != null) {
                String userAsString = JacksonUtil.toString(user);
                pushEntityEventToRuleEngine(tenantId, userId, user.getCustomerId(), TbMsgType.ENTITY_CREATED, userAsString, TbMsgMetaData.EMPTY);
            }
        } catch (Exception e) {
            log.warn("[{}][{}] Failed to push user action to rule engine: {}", tenantId, userId, TbMsgType.ENTITY_CREATED.name(), e);
        }
    }

    public ListenableFuture<Void> processUserCredentialsMsgFromCloud(TenantId tenantId, UserCredentialsUpdateMsg userCredentialsUpdateMsg) {
        try {
            cloudSynchronizationManager.getSync().set(true);

            super.updateUserCredentials(tenantId, userCredentialsUpdateMsg);
        } finally {
            cloudSynchronizationManager.getSync().remove();
        }
        return Futures.immediateFuture(null);
    }

    @Override
    public UplinkMsg convertCloudEventToUplink(CloudEvent cloudEvent) {
        UserId userId = new UserId(cloudEvent.getEntityId());
        switch (cloudEvent.getAction()) {
            case ADDED, UPDATED -> {
                User user = edgeCtx.getUserService().findUserById(cloudEvent.getTenantId(), userId);
                if (user != null) {
                    UpdateMsgType msgType = getUpdateMsgType(cloudEvent.getAction());
                    UplinkMsg.Builder builder = UplinkMsg.newBuilder()
                            .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                            .addUserUpdateMsg(EdgeMsgConstructorUtils.constructUserUpdatedMsg(msgType, user));
                    UserCredentials userCredentials = edgeCtx.getUserService().findUserCredentialsByUserId(cloudEvent.getTenantId(), userId);
                    if (userCredentials != null) {
                        builder.addUserCredentialsUpdateMsg(EdgeMsgConstructorUtils.constructUserCredentialsUpdatedMsg(userCredentials));
                    }
                    List<ApiKey> apiKeys = edgeCtx.getApiKeyService().findApiKeysByUserId(cloudEvent.getTenantId(), userId);
                    for (ApiKey apiKey : apiKeys) {
                        builder.addApiKeyUpdateMsg(EdgeMsgConstructorUtils.constructApiKeyUpdatedMsg(msgType, apiKey));
                    }
                    return builder.build();
                } else {
                    log.info("Skipping event as user was not found [{}]", cloudEvent);
                }
            }
            case DELETED -> {
                UpdateMsgType msgType = getUpdateMsgType(cloudEvent.getAction());
                Builder userUpdateMsg = UserUpdateMsg.newBuilder().setMsgType(msgType)
                        .setIdMSB(cloudEvent.getEntityId().getMostSignificantBits())
                        .setIdLSB(cloudEvent.getEntityId().getLeastSignificantBits());

                return UplinkMsg.newBuilder()
                        .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                        .addUserUpdateMsg(userUpdateMsg).build();
            }
            case CREDENTIALS_UPDATED -> {
                UserCredentials userCredentials = edgeCtx.getUserService().findUserCredentialsByUserId(cloudEvent.getTenantId(), userId);
                if (userCredentials != null) {
                    return UplinkMsg.newBuilder()
                            .setUplinkMsgId(EdgeUtils.nextPositiveInt())
                            .addUserCredentialsUpdateMsg(EdgeMsgConstructorUtils.constructUserCredentialsUpdatedMsg(userCredentials))
                            .build();
                }
            }
        }
        return null;
    }

    @Override
    public CloudEventType getCloudEventType() {
        return CloudEventType.USER;
    }

    @Override
    protected void setCustomerId(TenantId tenantId, CustomerId customerId, User user, UserUpdateMsg userUpdateMsg) {
        if (isCustomerNotExists(tenantId, user.getCustomerId())) {
            user.setCustomerId(null);
        }
    }

}
