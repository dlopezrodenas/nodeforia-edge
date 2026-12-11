// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.api;

import tech.nodeforia.server.common.data.id.CalculatedFieldId;
import tech.nodeforia.server.common.data.msg.TbMsgType;

import java.util.List;
import java.util.UUID;

public interface CalculatedFieldSystemAwareRequest {

    List<CalculatedFieldId> getPreviousCalculatedFieldIds();

    UUID getTbMsgId();

    TbMsgType getTbMsgType();

}
