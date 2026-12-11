// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.kv;

import tech.nodeforia.server.common.data.HasVersion;

/**
 * @author Andrew Shvayka
 */
public interface AttributeKvEntry extends KvEntry, HasVersion {

    long getLastUpdateTs();

}
