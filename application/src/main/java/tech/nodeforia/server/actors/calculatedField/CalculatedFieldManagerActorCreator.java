// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.calculatedField;

import tech.nodeforia.server.actors.ActorSystemContext;
import tech.nodeforia.server.actors.TbActor;
import tech.nodeforia.server.actors.TbActorId;
import tech.nodeforia.server.actors.TbEntityActorId;
import tech.nodeforia.server.actors.TbStringActorId;
import tech.nodeforia.server.actors.service.ContextBasedCreator;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;

public class CalculatedFieldManagerActorCreator extends ContextBasedCreator {

    private final TenantId tenantId;

    public CalculatedFieldManagerActorCreator(ActorSystemContext context, TenantId tenantId) {
        super(context);
        this.tenantId = tenantId;
    }

    @Override
    public TbActorId createActorId() {
        return new TbStringActorId("CFM|" + tenantId);
    }

    @Override
    public TbActor createActor() {
        return new CalculatedFieldManagerActor(context, tenantId);
    }

}
