// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query;

import tech.nodeforia.server.common.data.query.EntityKeyValueType;
import tech.nodeforia.server.common.data.query.KeyFilterPredicate;

public record EdqsFilter(DataKey key, EntityKeyValueType valueType, KeyFilterPredicate predicate) {

}
