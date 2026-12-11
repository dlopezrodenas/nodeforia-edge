// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.cf.configuration;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface OutputStrategy {

    @JsonIgnore
    OutputStrategyType getType();

    boolean hasContextOnlyChanges(OutputStrategy other);

    boolean hasRefreshContextOnlyChanges(OutputStrategy other);

}
