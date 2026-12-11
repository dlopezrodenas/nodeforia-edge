// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth.jwt;

import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.service.security.auth.AbstractAuthenticationProvider;
import tech.nodeforia.server.service.security.auth.RefreshAuthenticationToken;
import tech.nodeforia.server.service.security.auth.TokenOutdatingService;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.security.model.UserPrincipal;
import tech.nodeforia.server.service.security.model.token.JwtTokenFactory;
import tech.nodeforia.server.service.security.model.token.RawAccessJwtToken;
import tech.nodeforia.server.service.user.cache.UserAuthDetailsCache;

@Component
public class RefreshTokenAuthenticationProvider extends AbstractAuthenticationProvider {

    private final JwtTokenFactory tokenFactory;
    private final TokenOutdatingService tokenOutdatingService;

    public RefreshTokenAuthenticationProvider(JwtTokenFactory jwtTokenFactory, UserAuthDetailsCache userAuthDetailsCache,
                                              CustomerService customerService, TokenOutdatingService tokenOutdatingService) {
        super(customerService, userAuthDetailsCache);
        this.tokenFactory = jwtTokenFactory;
        this.tokenOutdatingService = tokenOutdatingService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        Assert.notNull(authentication, "No authentication data provided");
        RawAccessJwtToken rawAccessToken = (RawAccessJwtToken) authentication.getCredentials();
        SecurityUser unsafeUser = tokenFactory.parseRefreshToken(rawAccessToken.token());
        UserPrincipal principal = unsafeUser.getUserPrincipal();

        SecurityUser securityUser;
        if (principal.getType() == UserPrincipal.Type.USER_NAME) {
            securityUser = authenticateByUserId(TenantId.SYS_TENANT_ID, unsafeUser.getId());
        } else {
            securityUser = authenticateByPublicId(principal.getValue());
        }
        securityUser.setSessionId(unsafeUser.getSessionId());
        if (tokenOutdatingService.isOutdated(rawAccessToken.token(), securityUser.getId())) {
            throw new CredentialsExpiredException("Token is outdated");
        }

        return new RefreshAuthenticationToken(securityUser);
    }

    private SecurityUser authenticateByPublicId(String publicId) {
        return super.authenticateByPublicId(publicId, "Refresh token", null);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return (RefreshAuthenticationToken.class.isAssignableFrom(authentication));
    }

}
