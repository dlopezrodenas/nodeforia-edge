// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.aware;

import tech.nodeforia.server.common.data.id.CustomerId;

public interface CustomerAwareMsg {

	CustomerId getCustomerId();
	
}
