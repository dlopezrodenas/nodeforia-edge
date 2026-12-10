// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package org.thingsboard.server.dao.cloud;

public interface CloudSynchronizationManager {

    ThreadLocal<Boolean> getSync();

    boolean isSync();
}
