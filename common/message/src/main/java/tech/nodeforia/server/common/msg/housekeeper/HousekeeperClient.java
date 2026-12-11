// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.housekeeper;

import tech.nodeforia.server.common.data.housekeeper.HousekeeperTask;

public interface HousekeeperClient {

    void submitTask(HousekeeperTask task);

}
