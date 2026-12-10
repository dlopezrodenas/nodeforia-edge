// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package org.thingsboard.server.queue;

public interface TbEdgeQueueAdmin extends TbQueueAdmin {

    void syncEdgeNotificationsOffsets(String fatGroupId, String newGroupId);

}
