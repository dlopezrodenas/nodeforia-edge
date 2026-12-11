// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.lwm2m;

import tech.nodeforia.server.common.data.device.profile.lwm2m.bootstrap.LwM2MServerSecurityConfigDefault;

public interface LwM2MService {

    LwM2MServerSecurityConfigDefault getServerSecurityInfo(boolean bootstrapServer);

}
