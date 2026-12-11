// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query;

import lombok.Data;
import tech.nodeforia.server.common.data.query.EntityFilter;

import java.util.List;

@Data
public abstract class EdqsQuery {

    private final EntityFilter entityFilter;
    private final boolean hasKeyFilters;
    private final List<EdqsFilter> keyFilters;

}
