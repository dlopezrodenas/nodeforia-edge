// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.edge.stats;

import lombok.Data;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.concurrent.atomic.AtomicLong;

@Data
public class MsgCounters {

    private final TenantId tenantId;
    private final AtomicLong msgsAdded = new AtomicLong();
    private final AtomicLong msgsPushed = new AtomicLong();
    private final AtomicLong msgsPermanentlyFailed = new AtomicLong();
    private final AtomicLong msgsTmpFailed = new AtomicLong();
    private final AtomicLong msgsLag = new AtomicLong();

    public void clear() {
        msgsAdded.set(0);
        msgsPushed.set(0);
        msgsPermanentlyFailed.set(0);
        msgsTmpFailed.set(0);
        msgsLag.set(0);
    }

}
