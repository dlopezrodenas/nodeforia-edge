// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query;

import lombok.Builder;
import tech.nodeforia.server.common.data.query.EntityFilter;

import java.util.List;

public class EdqsCountQuery extends EdqsQuery {

    @Builder
    EdqsCountQuery(EntityFilter entityFilter, boolean hasKeyFilters, List<EdqsFilter> keyFilters) {
        super(entityFilter, hasKeyFilters, keyFilters);
    }

}
