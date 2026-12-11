// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.widgets.type;

import tech.nodeforia.server.common.data.widget.WidgetTypeDetails;
import tech.nodeforia.server.service.entitiy.SimpleTbEntityService;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface TbWidgetTypeService extends SimpleTbEntityService<WidgetTypeDetails> {

    WidgetTypeDetails save(WidgetTypeDetails widgetTypeDetails, boolean updateExistingByFqn, SecurityUser user) throws Exception;

}
