// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.util;

import tech.nodeforia.server.common.data.ObjectType;
import tech.nodeforia.server.common.data.edqs.EdqsObject;
import tech.nodeforia.server.common.data.edqs.EdqsObjectKey;

public interface EdqsMapper {

    <T extends EdqsObject> byte[] serialize(T value);

    EdqsObject deserialize(ObjectType type, byte[] bytes, boolean onlyKey);

    <T extends EdqsObject> EdqsObjectKey getKey(T object);

}
