// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.env.Environment;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.exception.ThingsboardErrorCode;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.EntityIdFactory;
import tech.nodeforia.server.dao.alarm.AlarmService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.edge.EdgeService;
import tech.nodeforia.server.dao.entity.EntityService;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.service.sync.vc.EntitiesVersionControlService;
import tech.nodeforia.server.service.telemetry.AlarmSubscriptionService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
public abstract class AbstractTbEntityService {

    @Autowired
    private Environment env;

    @Autowired(required = false)
    protected TbLogEntityActionService logEntityActionService;
    @Autowired(required = false)
    protected EdgeService edgeService;
    @Autowired
    protected AlarmService alarmService;
    @Autowired
    @Lazy
    protected AlarmSubscriptionService alarmSubscriptionService;
    @Autowired
    protected CustomerService customerService;
    @Autowired
    protected TbClusterService tbClusterService;
    @Autowired(required = false)
    @Lazy
    private EntitiesVersionControlService vcService;
    @Autowired
    protected EntityService entityService;

    protected boolean isTestProfile() {
        return Set.of(this.env.getActiveProfiles()).contains("test");
    }

    protected <T> T checkNotNull(T reference) throws ThingsboardException {
        return checkNotNull(reference, "Requested item wasn't found!");
    }

    protected <T> T checkNotNull(T reference, String notFoundMessage) throws ThingsboardException {
        if (reference == null) {
            throw new ThingsboardException(notFoundMessage, ThingsboardErrorCode.ITEM_NOT_FOUND);
        }
        return reference;
    }

    protected <T> T checkNotNull(Optional<T> reference) throws ThingsboardException {
        return checkNotNull(reference, "Requested item wasn't found!");
    }

    protected <T> T checkNotNull(Optional<T> reference, String notFoundMessage) throws ThingsboardException {
        if (reference.isPresent()) {
            return reference.get();
        } else {
            throw new ThingsboardException(notFoundMessage, ThingsboardErrorCode.ITEM_NOT_FOUND);
        }
    }

    protected <I extends EntityId> I emptyId(EntityType entityType) {
        return (I) EntityIdFactory.getByTypeAndUuid(entityType, ModelConstants.NULL_UUID);
    }

    protected <I extends EntityId> I getOrEmptyId(I entityId, EntityType entityType) {
        return entityId == null ? emptyId(entityType) : entityId;
    }

    protected ListenableFuture<UUID> autoCommit(User user, EntityId entityId) {
        if (vcService != null) {
            return vcService.autoCommit(user, entityId);
        } else {
            // We do not support auto-commit for rule engine
            return Futures.immediateFailedFuture(new RuntimeException("Operation not supported!"));
        }
    }

    protected ListenableFuture<UUID> autoCommit(User user, EntityType entityType, List<UUID> entityIds) {
        if (vcService != null) {
            return vcService.autoCommit(user, entityType, entityIds);
        } else {
            // We do not support auto-commit for rule engine
            return Futures.immediateFailedFuture(new RuntimeException("Operation not supported!"));
        }
    }

}
