// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edqs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.ObjectType;
import tech.nodeforia.server.common.data.edqs.EdqsState.EdqsSyncStatus;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EdqsSyncState {
    private EdqsSyncStatus status;
    private Set<ObjectType> objectTypes;
}
