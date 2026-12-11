// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.edqs.query.SortableEntityData;

import java.util.List;

public interface EntityQueryProcessor {

    List<SortableEntityData> processQuery();

    long count();

}
