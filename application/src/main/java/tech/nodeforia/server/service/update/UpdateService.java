// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.update;

import tech.nodeforia.server.common.data.UpdateMessage;

public interface UpdateService {

    UpdateMessage checkUpdates();

}
