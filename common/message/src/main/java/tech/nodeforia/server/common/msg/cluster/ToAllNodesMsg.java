// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.cluster;

import tech.nodeforia.server.common.msg.TbActorMsg;

import java.io.Serializable;

/**
 * @author Andrew Shvayka
 */
public interface ToAllNodesMsg extends Serializable, TbActorMsg {
}
