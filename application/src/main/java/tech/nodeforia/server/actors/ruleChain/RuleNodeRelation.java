// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.ruleChain;

import lombok.Data;
import tech.nodeforia.server.common.data.id.EntityId;

/**
 * Created by ashvayka on 19.03.18.
 */

@Data
final class RuleNodeRelation {

    private final EntityId in;
    private final EntityId out;
    private final String type;

}
