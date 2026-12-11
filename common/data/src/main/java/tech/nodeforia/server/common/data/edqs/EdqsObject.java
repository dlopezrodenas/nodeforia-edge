// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.edqs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import tech.nodeforia.server.common.data.ObjectType;

public interface EdqsObject {

    @JsonIgnore
    String stringKey();

    @JsonIgnore
    Long version();

    @JsonIgnore
    ObjectType type();

}
