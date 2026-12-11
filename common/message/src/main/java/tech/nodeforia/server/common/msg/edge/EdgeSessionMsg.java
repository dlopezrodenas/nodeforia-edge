// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.edge;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.MsgType;

import java.io.Serializable;

public interface EdgeSessionMsg extends Serializable {

    TenantId getTenantId();

    MsgType getMsgType();

}
