// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.vc.data;

import lombok.Data;
import tech.nodeforia.server.common.data.sync.ie.EntityExportData;
import tech.nodeforia.server.common.data.sync.ie.EntityImportSettings;

@Data
public class ReimportTask {

    private final EntityExportData data;
    private final EntityImportSettings settings;

}
