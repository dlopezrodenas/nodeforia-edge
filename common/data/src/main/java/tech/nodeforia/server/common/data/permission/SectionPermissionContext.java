// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.permission;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class SectionPermissionContext {

    private static final ThreadLocal<Set<UUID>> SCOPED_SECTION_IDS = new ThreadLocal<>();

    private SectionPermissionContext() {
    }

    public static void setScopedSectionIds(Set<UUID> sectionIds) {
        if (sectionIds == null || sectionIds.isEmpty()) {
            SCOPED_SECTION_IDS.remove();
        } else {
            SCOPED_SECTION_IDS.set(new LinkedHashSet<>(sectionIds));
        }
    }

    public static Set<UUID> getScopedSectionIds() {
        return SCOPED_SECTION_IDS.get();
    }

    public static void clear() {
        SCOPED_SECTION_IDS.remove();
    }
}
