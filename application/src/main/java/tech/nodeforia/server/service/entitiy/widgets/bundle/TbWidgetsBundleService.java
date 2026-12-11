// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.widgets.bundle;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.id.WidgetTypeId;
import tech.nodeforia.server.common.data.id.WidgetsBundleId;
import tech.nodeforia.server.common.data.widget.WidgetsBundle;
import tech.nodeforia.server.service.entitiy.SimpleTbEntityService;

import java.util.List;

public interface TbWidgetsBundleService extends SimpleTbEntityService<WidgetsBundle> {

    void updateWidgetsBundleWidgetTypes(WidgetsBundleId widgetsBundleId, List<WidgetTypeId> widgetTypeIds, User user) throws Exception;

    void updateWidgetsBundleWidgetFqns(WidgetsBundleId widgetsBundleId, List<String> widgetFqns, User user) throws Exception;


}
