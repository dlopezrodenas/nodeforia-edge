// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport;

import lombok.Getter;
import tech.nodeforia.server.common.data.DeviceProfile;
import tech.nodeforia.server.queue.discovery.event.TbApplicationEvent;

public final class DeviceProfileUpdatedEvent extends TbApplicationEvent {

    @Getter
    private final DeviceProfile deviceProfile;

    public DeviceProfileUpdatedEvent(DeviceProfile deviceProfile) {
        super(new Object());
        this.deviceProfile = deviceProfile;
    }
}
