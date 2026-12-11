// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.data;

import lombok.ToString;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.edqs.fields.AssetFields;

import java.util.UUID;

@ToString(callSuper = true)
public class AssetData extends ProfileAwareData<AssetFields> {

    public AssetData(UUID id) {
        super(id);
    }

    @Override
    public EntityType getEntityType() {
        return EntityType.ASSET;
    }

}
