// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.widget;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.id.WidgetTypeId;
import tech.nodeforia.server.common.data.id.WidgetsBundleId;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WidgetsBundleWidget {

    private WidgetsBundleId widgetsBundleId;
    private WidgetTypeId widgetTypeId;
    private int widgetTypeOrder;

}
