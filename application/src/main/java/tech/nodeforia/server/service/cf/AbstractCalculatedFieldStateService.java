// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import tech.nodeforia.server.actors.ActorSystemContext;
import tech.nodeforia.server.actors.calculatedField.CalculatedFieldStateRestoreMsg;
import tech.nodeforia.server.common.data.DataConstants;
import tech.nodeforia.server.common.data.exception.TenantNotFoundException;
import tech.nodeforia.server.common.msg.CalculatedFieldStatePartitionRestoreMsg;
import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.exception.CalculatedFieldStateException;
import tech.nodeforia.server.gen.transport.TransportProtos.CalculatedFieldStateProto;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldMsg;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.common.state.QueueStateService;
import tech.nodeforia.server.queue.discovery.QueueKey;
import tech.nodeforia.server.service.cf.ctx.CalculatedFieldEntityCtxId;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldState;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import static tech.nodeforia.server.utils.CalculatedFieldUtils.fromProto;
import static tech.nodeforia.server.utils.CalculatedFieldUtils.toProto;

@Slf4j
public abstract class AbstractCalculatedFieldStateService implements CalculatedFieldStateService {

    @Autowired
    @Lazy
    private ActorSystemContext actorSystemContext;

    protected QueueStateService<TbProtoQueueMsg<ToCalculatedFieldMsg>, TbProtoQueueMsg<CalculatedFieldStateProto>> stateService;

    @Override
    public final void persistState(CalculatedFieldEntityCtxId stateId, CalculatedFieldState state, TbCallback callback) {
        if (state.isSizeExceedsLimit()) {
            throw new CalculatedFieldStateException("State size exceeds the maximum allowed limit. The state will not be persisted to RocksDB.");
        }
        doPersist(stateId, toProto(stateId, state), callback);
    }

    protected abstract void doPersist(CalculatedFieldEntityCtxId stateId, CalculatedFieldStateProto stateMsgProto, TbCallback callback);

    @Override
    public final void deleteState(CalculatedFieldEntityCtxId stateId, TbCallback callback) {
        doRemove(stateId, callback);
    }

    protected abstract void doRemove(CalculatedFieldEntityCtxId stateId, TbCallback callback);

    protected void processRestoredState(CalculatedFieldStateProto stateMsg, TopicPartitionInfo partition, TbCallback callback) {
        var id = fromProto(stateMsg.getId());
        if (partition == null) {
            try {
                partition = actorSystemContext.resolve(ServiceType.TB_RULE_ENGINE, DataConstants.CF_QUEUE_NAME, id.tenantId(), id.entityId());
            } catch (TenantNotFoundException e) {
                log.debug("Skipping CF state msg for non-existing tenant {}", id.tenantId());
                return;
            }
        }
        var state = fromProto(id, stateMsg);
        processRestoredState(id, state, partition, callback);
    }

    protected void processRestoredState(CalculatedFieldEntityCtxId id, CalculatedFieldState state, TopicPartitionInfo partition, TbCallback callback) {
        partition = partition.withTopic(DataConstants.CF_STATES_QUEUE_NAME);
        actorSystemContext.tellWithHighPriority(new CalculatedFieldStateRestoreMsg(id, state, partition, callback));
    }

    @Override
    public void restore(QueueKey queueKey, Set<TopicPartitionInfo> partitions) {
        stateService.update(queueKey, partitions, new QueueStateService.RestoreCallback() {
            @Override
            public void onAllPartitionsRestored() {
            }

            @Override
            public void onPartitionRestored(TopicPartitionInfo partition) {
                partition = partition.withTopic(DataConstants.CF_STATES_QUEUE_NAME);
                actorSystemContext.tellWithHighPriority(new CalculatedFieldStatePartitionRestoreMsg(partition));
            }
        });
    }

    @Override
    public void delete(Set<TopicPartitionInfo> partitions) {
        stateService.delete(partitions);
    }

    @Override
    public Set<TopicPartitionInfo> getPartitions() {
        return stateService.getPartitions().values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
    }

    @Override
    public void stop() {
        stateService.stop();
    }

}
