// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.component;

import lombok.Data;
import tech.nodeforia.rule.engine.api.RuleNode;

@Data
public class RuleNodeClassInfo {

    private final Class<?> clazz;
    private final RuleNode annotation;

    public String getClassName(){
        return clazz.getName();
    }

    public String getSimpleName() {
        return clazz.getSimpleName();
    }

    public int getCurrentVersion() {
        return annotation.version();
    }

    public boolean isVersioned() {
        return annotation.version() > 0;
    }

}
