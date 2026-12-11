// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.vc;

import lombok.AllArgsConstructor;
import lombok.Data;
import tech.nodeforia.server.common.data.sync.vc.VersionCreationResult;
import tech.nodeforia.server.common.data.sync.vc.VersionLoadResult;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class VersionControlTaskCacheEntry implements Serializable {

    private static final long serialVersionUID = -7875992200801588119L;

    private VersionCreationResult exportResult;
    private VersionLoadResult importResult;

    public static VersionControlTaskCacheEntry newForExport(VersionCreationResult result) {
        return new VersionControlTaskCacheEntry(result, null);
    }

    public static VersionControlTaskCacheEntry newForImport(VersionLoadResult result) {
        return new VersionControlTaskCacheEntry(null, result);
    }


}
