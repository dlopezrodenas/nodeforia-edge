// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.server.common;

import tech.nodeforia.common.util.ThingsBoardExecutors;

import java.util.concurrent.ExecutorService;

public abstract class LwM2MExecutorAwareService {

    protected ExecutorService executor;

    protected abstract int getExecutorSize();

    protected abstract String getExecutorName();

    protected void init() {
        this.executor = ThingsBoardExecutors.newWorkStealingPool(getExecutorSize(), getExecutorName());
    }

    public void destroy() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

}
