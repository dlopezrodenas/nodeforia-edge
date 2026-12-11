// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import tech.nodeforia.server.actors.ActorSystemContext;
import tech.nodeforia.server.actors.TbActor;
import tech.nodeforia.server.actors.TbActorId;
import tech.nodeforia.server.actors.TbCalculatedFieldEntityActorId;
import tech.nodeforia.server.actors.TbEntityActorId;
import tech.nodeforia.server.actors.device.DeviceActor;
import tech.nodeforia.server.actors.service.ContextBasedCreator;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;

public class CalculatedFieldEntityActorCreator extends ContextBasedCreator {

    private final TenantId tenantId;
    private final EntityId entityId;

    public CalculatedFieldEntityActorCreator(ActorSystemContext context, TenantId tenantId, EntityId entityId) {
        super(context);
        this.tenantId = tenantId;
        this.entityId = entityId;
    }

    @Override
    public TbActorId createActorId() {
        return new TbCalculatedFieldEntityActorId(entityId);
    }

    @Override
    public TbActor createActor() {
        return new CalculatedFieldEntityActor(context, tenantId, entityId);
    }

}
