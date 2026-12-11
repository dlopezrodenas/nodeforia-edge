// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query;

import lombok.Data;
import tech.nodeforia.server.common.data.edqs.DataPoint;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.EntityIdFactory;
import tech.nodeforia.server.edqs.data.EntityData;

import java.util.UUID;

@Data
public class SortableEntityData {

    private final EntityData entityData;
    private DataPoint sortValue;

    public UUID getId(){
        return entityData.getId();
    }

    public EntityId getEntityId() {
        return EntityIdFactory.getByTypeAndUuid(entityData.getEntityType(), entityData.getId());
    }
}
