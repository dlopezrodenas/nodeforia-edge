// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.cloud;

public interface CloudSynchronizationManager {

    ThreadLocal<Boolean> getSync();

    boolean isSync();
}
