// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import tech.nodeforia.server.common.data.kv.AttributeKvEntry;
import tech.nodeforia.server.common.data.kv.BaseAttributeKvEntry;
import tech.nodeforia.server.common.data.kv.BooleanDataEntry;
import tech.nodeforia.server.common.data.kv.DoubleDataEntry;
import tech.nodeforia.server.common.data.kv.JsonDataEntry;
import tech.nodeforia.server.common.data.kv.KvEntry;
import tech.nodeforia.server.common.data.kv.LongDataEntry;
import tech.nodeforia.server.common.data.kv.StringDataEntry;
import tech.nodeforia.server.dao.model.ToData;

import java.io.Serializable;

import static tech.nodeforia.server.dao.model.ModelConstants.BOOLEAN_VALUE_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.DOUBLE_VALUE_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.JSON_VALUE_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.LAST_UPDATE_TS_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.LONG_VALUE_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.STRING_VALUE_COLUMN;
import static tech.nodeforia.server.dao.model.ModelConstants.VERSION_COLUMN;

@Data
@Entity
@Table(name = "attribute_kv")
public class AttributeKvEntity implements ToData<AttributeKvEntry>, Serializable {

    @EmbeddedId
    private AttributeKvCompositeKey id;

    @Column(name = BOOLEAN_VALUE_COLUMN)
    private Boolean booleanValue;

    @Column(name = STRING_VALUE_COLUMN)
    private String strValue;

    @Column(name = LONG_VALUE_COLUMN)
    private Long longValue;

    @Column(name = DOUBLE_VALUE_COLUMN)
    private Double doubleValue;

    @Column(name = JSON_VALUE_COLUMN)
    private String jsonValue;

    @Column(name = LAST_UPDATE_TS_COLUMN)
    private Long lastUpdateTs;

    @Column(name = VERSION_COLUMN)
    private Long version;

    @Transient
    protected String strKey;

    @Override
    public AttributeKvEntry toData() {
        KvEntry kvEntry = null;
        if (strValue != null) {
            kvEntry = new StringDataEntry(strKey, strValue);
        } else if (booleanValue != null) {
            kvEntry = new BooleanDataEntry(strKey, booleanValue);
        } else if (doubleValue != null) {
            kvEntry = new DoubleDataEntry(strKey, doubleValue);
        } else if (longValue != null) {
            kvEntry = new LongDataEntry(strKey, longValue);
        } else if (jsonValue != null) {
            kvEntry = new JsonDataEntry(strKey, jsonValue);
        }

        return new BaseAttributeKvEntry(kvEntry, lastUpdateTs, version);
    }
}
