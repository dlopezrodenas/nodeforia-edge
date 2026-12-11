// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.customer;

import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.NameConflictStrategy;
import tech.nodeforia.server.service.entitiy.SimpleTbEntityService;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface TbCustomerService extends SimpleTbEntityService<Customer> {

    Customer save(Customer customer, NameConflictStrategy nameConflictStrategy, SecurityUser user) throws Exception;

}
