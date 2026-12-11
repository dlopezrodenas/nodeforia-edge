// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.definition;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.asset.AssetProfile;

@Data
@EqualsAndHashCode(callSuper = true)
public class AssetProfileDefinition extends AssetProfile {

    private String jsonId;

}
