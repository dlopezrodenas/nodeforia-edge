// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.user;

import jakarta.servlet.http.HttpServletRequest;
import tech.nodeforia.server.common.data.UserActivationLink;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;

public interface TbUserService {

    User save(TenantId tenantId, CustomerId customerId, User tbUser, boolean sendActivationMail, HttpServletRequest request, User user) throws ThingsboardException;

    void delete(TenantId tenantId, CustomerId customerId, User user, User responsibleUser) throws ThingsboardException;

    UserActivationLink getActivationLink(TenantId tenantId, CustomerId customerId, UserId userId, HttpServletRequest request) throws ThingsboardException;

}
