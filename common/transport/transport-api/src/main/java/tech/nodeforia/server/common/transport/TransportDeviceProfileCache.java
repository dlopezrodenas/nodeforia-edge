// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport;

import tech.nodeforia.server.common.data.DeviceProfile;
import tech.nodeforia.server.common.data.id.DeviceProfileId;
import tech.nodeforia.server.gen.transport.TransportProtos;

public interface TransportDeviceProfileCache {

    DeviceProfile getOrCreate(DeviceProfileId id, TransportProtos.DeviceProfileProto proto);

    DeviceProfile get(DeviceProfileId id);

    void put(DeviceProfile profile);

    DeviceProfile put(TransportProtos.DeviceProfileProto proto);

    void evict(DeviceProfileId id);

}
