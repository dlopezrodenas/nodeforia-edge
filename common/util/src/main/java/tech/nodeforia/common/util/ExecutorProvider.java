// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.common.util;

import java.util.concurrent.ScheduledExecutorService;

public interface ExecutorProvider {

    ScheduledExecutorService getExecutor();
}
