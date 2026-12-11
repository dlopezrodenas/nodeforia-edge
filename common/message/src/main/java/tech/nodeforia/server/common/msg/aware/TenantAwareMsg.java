// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.aware;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.TbActorMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;

public interface TenantAwareMsg extends TbActorMsg {

	TenantId getTenantId();

	default TbCallback getCallback() {
		return TbCallback.EMPTY;
	}

}
