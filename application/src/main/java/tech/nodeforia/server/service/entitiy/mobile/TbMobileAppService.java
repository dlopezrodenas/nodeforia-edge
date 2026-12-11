// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.mobile;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.mobile.app.MobileApp;

public interface TbMobileAppService {

    MobileApp save(MobileApp mobileApp, User user) throws Exception;

    void delete(MobileApp mobileApp, User user);

}
