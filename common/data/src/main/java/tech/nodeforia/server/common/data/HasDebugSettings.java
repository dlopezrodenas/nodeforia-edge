// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data;

import tech.nodeforia.server.common.data.debug.DebugSettings;

public interface HasDebugSettings {

    @Deprecated
    boolean isDebugMode();

    @Deprecated
    void setDebugMode(boolean debugMode);

    DebugSettings getDebugSettings();

    void setDebugSettings(DebugSettings debugSettings);

}
