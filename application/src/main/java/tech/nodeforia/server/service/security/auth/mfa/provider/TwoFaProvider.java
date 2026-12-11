// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth.mfa.provider;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.security.model.mfa.account.TwoFaAccountConfig;
import tech.nodeforia.server.common.data.security.model.mfa.provider.TwoFaProviderConfig;
import tech.nodeforia.server.common.data.security.model.mfa.provider.TwoFaProviderType;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface TwoFaProvider<C extends TwoFaProviderConfig, A extends TwoFaAccountConfig> {

    A generateNewAccountConfig(User user, C providerConfig);

    default void prepareVerificationCode(SecurityUser user, C providerConfig, A accountConfig) throws ThingsboardException {}

    boolean checkVerificationCode(SecurityUser user, String code, C providerConfig, A accountConfig);

    default void check(TenantId tenantId) throws ThingsboardException {};


    TwoFaProviderType getType();

}
