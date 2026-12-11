// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.eventsourcing;

public class ResetQueueOffsetEvent {

    public static final ResetQueueOffsetEvent INSTANCE = new ResetQueueOffsetEvent();

    private ResetQueueOffsetEvent() {}
}
