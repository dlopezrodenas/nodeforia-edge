// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.widget;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.List;

@Data
@Builder
public class WidgetTypeFilter {

    private TenantId tenantId;
    private boolean fullSearch;
    private boolean scadaFirst;
    DeprecatedFilter deprecatedFilter;
    List<String> widgetTypes;

}
