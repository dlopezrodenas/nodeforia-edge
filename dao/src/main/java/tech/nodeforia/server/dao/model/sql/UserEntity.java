// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.dao.model.BaseVersionedEntity;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.dao.util.mapping.JsonConverter;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = ModelConstants.USER_PG_HIBERNATE_TABLE_NAME)
public class UserEntity extends BaseVersionedEntity<User> {

    @Column(name = ModelConstants.USER_TENANT_ID_PROPERTY)
    private UUID tenantId;

    @Column(name = ModelConstants.USER_CUSTOMER_ID_PROPERTY)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = ModelConstants.USER_AUTHORITY_PROPERTY)
    private Authority authority;

    @Enumerated(EnumType.STRING)
    @Column(name = ModelConstants.USER_ROLE_PROPERTY)
    private UserRole userRole;

    @Column(name = ModelConstants.USER_EMAIL_PROPERTY, unique = true)
    private String email;

    @Column(name = ModelConstants.USER_FIRST_NAME_PROPERTY)
    private String firstName;

    @Column(name = ModelConstants.USER_LAST_NAME_PROPERTY)
    private String lastName;

    @Column(name = ModelConstants.PHONE_PROPERTY)
    private String phone;

    @Convert(converter = JsonConverter.class)
    @Column(name = ModelConstants.USER_ADDITIONAL_INFO_PROPERTY)
    private JsonNode additionalInfo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = ModelConstants.USER_SECTION_TABLE_NAME, joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = ModelConstants.SECTION_ID_PROPERTY, columnDefinition = "uuid")
    private Set<UUID> sectionIds = new LinkedHashSet<>();

    public UserEntity() {
    }

    public UserEntity(User user) {
        super(user);
        this.authority = user.getAuthority();
        this.userRole = user.getUserRole();
        if (user.getTenantId() != null) {
            this.tenantId = user.getTenantId().getId();
        }
        if (user.getCustomerId() != null) {
            this.customerId = user.getCustomerId().getId();
        }
        this.email = user.getEmail();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.phone = user.getPhone();
        this.additionalInfo = user.getAdditionalInfo();
        if (user.getSectionIds() != null) {
            user.getSectionIds().forEach(sectionId -> this.sectionIds.add(sectionId.getId()));
        }
    }

    @Override
    public User toData() {
        User user = new User(new UserId(this.getUuid()));
        user.setCreatedTime(createdTime);
        user.setVersion(version);
        user.setAuthority(authority);
        user.setUserRole(userRole);
        if (tenantId != null) {
            user.setTenantId(TenantId.fromUUID(tenantId));
        }
        if (customerId != null) {
            user.setCustomerId(new CustomerId(customerId));
        }
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAdditionalInfo(additionalInfo);
        if (sectionIds != null) {
            sectionIds.forEach(sectionId -> user.getSectionIds().add(new SectionId(sectionId)));
        }
        return user;
    }

}
