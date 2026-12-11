// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface SimpleTbEntityService<T> {

    default T save(T entity) throws Exception {
        return save(entity, null);
    }

    T save(T entity, SecurityUser user) throws Exception;

    void delete(T entity, User user);

}
