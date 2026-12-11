// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.auth.oauth2;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.oauth2.OAuth2Client;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.controller.AbstractControllerTest;
import tech.nodeforia.server.dao.oauth2.OAuth2User;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.dao.user.UserService;
import tech.nodeforia.server.service.security.model.SecurityUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DaoSqlTest
public class OAuth2ClientMapperTest extends AbstractControllerTest {

    @Autowired
    private BasicOAuth2ClientMapper basicOAuth2ClientMapper;
    @Autowired
    private UserService userService;

    @Test
    public void testShouldFindUserOfOwnTenant() throws Exception {
        loginTenantAdmin();
        OAuth2Client tenantClient = doPost("/api/oauth2/client", createOauth2Client(tenantId, "tenant client"), OAuth2Client.class);

        OAuth2User oAuth2User = new OAuth2User();
        oAuth2User.setEmail(TENANT_ADMIN_EMAIL);

        SecurityUser securityUser = basicOAuth2ClientMapper.getOrCreateSecurityUserFromOAuth2User(oAuth2User, tenantClient);
        assertThat(securityUser.getTenantId()).isEqualTo(tenantId);
        assertThat(securityUser.getAuthority()).isEqualTo(Authority.TENANT_ADMIN);
    }

    @Test
    public void testShouldNotFindUserOfAnotherTenant() throws Exception {
        loginDifferentTenant();
        loginTenantAdmin();
        OAuth2Client tenantClient = doPost("/api/oauth2/client", createOauth2Client(tenantId, "tenant client"), OAuth2Client.class);

        // the email attribute is controlled by the identity provider behind the client
        OAuth2User oAuth2User = new OAuth2User();
        oAuth2User.setEmail(DIFFERENT_TENANT_ADMIN_EMAIL);

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> basicOAuth2ClientMapper.getOrCreateSecurityUserFromOAuth2User(oAuth2User, tenantClient));
        assertThat(exception.getMessage()).isEqualTo("User not found: " + DIFFERENT_TENANT_ADMIN_EMAIL);

        User differentTenantAdmin = userService.findUserByEmail(TenantId.SYS_TENANT_ID, DIFFERENT_TENANT_ADMIN_EMAIL);
        assertThat(differentTenantAdmin.getTenantId()).isEqualTo(differentTenantId);

        loginSysAdmin();
        deleteDifferentTenant();
    }

    @Test
    public void testShouldNotFindSysAdmin() throws Exception {
        loginTenantAdmin();
        OAuth2Client tenantClient = doPost("/api/oauth2/client", createOauth2Client(tenantId, "tenant client"), OAuth2Client.class);

        OAuth2User oAuth2User = new OAuth2User();
        oAuth2User.setEmail(SYS_ADMIN_EMAIL);

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> basicOAuth2ClientMapper.getOrCreateSecurityUserFromOAuth2User(oAuth2User, tenantClient));
        assertThat(exception.getMessage()).isEqualTo("User not found: " + SYS_ADMIN_EMAIL);

        User sysAdmin = userService.findUserByEmail(TenantId.SYS_TENANT_ID, SYS_ADMIN_EMAIL);
        assertThat(sysAdmin.getAuthority()).isEqualTo(Authority.SYS_ADMIN);
    }

    @Test
    public void testShouldCreateUserInClientTenant() throws Exception {
        loginDifferentTenant();
        loginTenantAdmin();
        OAuth2Client tenantClient = doPost("/api/oauth2/client", createOauth2Client(tenantId, "tenant client"), OAuth2Client.class);

        // a custom mapper endpoint may return any tenant id; the client's own tenant must win
        String email = "userA@corporation.gmail.com";
        OAuth2User oAuth2User = new OAuth2User();
        oAuth2User.setEmail(email);
        oAuth2User.setTenantId(differentTenantId);

        basicOAuth2ClientMapper.getOrCreateSecurityUserFromOAuth2User(oAuth2User, tenantClient);

        User created = userService.findUserByEmail(TenantId.SYS_TENANT_ID, email);
        assertThat(created.getTenantId()).isEqualTo(tenantId);

        loginSysAdmin();
        deleteDifferentTenant();
    }

}
