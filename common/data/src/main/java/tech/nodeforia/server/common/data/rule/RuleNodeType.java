// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.rule;

import java.util.List;

/** Resolves built-in rule node names without rewriting persisted or synchronized metadata. */
public final class RuleNodeType {

    private static final String LEGACY_PREFIX = "org.thingsboard.rule.engine.";
    private static final String CURRENT_PREFIX = "tech.nodeforia.rule.engine.";

    private RuleNodeType() {
    }

    public static String currentName(String name) {
        if (name != null && name.startsWith(LEGACY_PREFIX)) {
            return CURRENT_PREFIX + name.substring(LEGACY_PREFIX.length());
        }
        return name;
    }

    public static List<String> equivalentNames(String name) {
        String current = currentName(name);
        if (current.startsWith(CURRENT_PREFIX)) {
            return List.of(current, LEGACY_PREFIX + current.substring(CURRENT_PREFIX.length()));
        }
        return List.of(name);
    }

    public static Class<?> loadClass(String name) throws ClassNotFoundException {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            String current = currentName(name);
            if (name.equals(current)) {
                throw e;
            }
            return Class.forName(current);
        }
    }
}
