// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.id.AssetId;
import tech.nodeforia.server.common.data.id.AssetProfileId;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.model.BaseVersionedEntity;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.dao.util.mapping.JsonConverter;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import static tech.nodeforia.server.dao.model.ModelConstants.ASSET_CUSTOMER_ID_PROPERTY;
import static tech.nodeforia.server.dao.model.ModelConstants.ASSET_LABEL_PROPERTY;
import static tech.nodeforia.server.dao.model.ModelConstants.ASSET_NAME_PROPERTY;
import static tech.nodeforia.server.dao.model.ModelConstants.ASSET_TENANT_ID_PROPERTY;
import static tech.nodeforia.server.dao.model.ModelConstants.ASSET_TYPE_PROPERTY;
import static tech.nodeforia.server.dao.model.ModelConstants.EXTERNAL_ID_PROPERTY;

@Data
@EqualsAndHashCode(callSuper = true)
@MappedSuperclass
public abstract class AbstractAssetEntity<T extends Asset> extends BaseVersionedEntity<T> {

    @Column(name = ASSET_TENANT_ID_PROPERTY)
    private UUID tenantId;

    @Column(name = ASSET_CUSTOMER_ID_PROPERTY)
    private UUID customerId;

    @Column(name = ASSET_NAME_PROPERTY)
    private String name;

    @Column(name = ASSET_TYPE_PROPERTY)
    private String type;

    @Column(name = ASSET_LABEL_PROPERTY)
    private String label;

    @Convert(converter = JsonConverter.class)
    @Column(name = ModelConstants.ASSET_ADDITIONAL_INFO_PROPERTY)
    private JsonNode additionalInfo;

    @Column(name = ModelConstants.ASSET_ASSET_PROFILE_ID_PROPERTY, columnDefinition = "uuid")
    private UUID assetProfileId;

    @Column(name = EXTERNAL_ID_PROPERTY)
    private UUID externalId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = ModelConstants.ASSET_SECTION_TABLE_NAME, joinColumns = @JoinColumn(name = "asset_id"))
    @Column(name = ModelConstants.SECTION_ID_PROPERTY, columnDefinition = "uuid")
    private Set<UUID> sectionIds = new LinkedHashSet<>();

    public AbstractAssetEntity() {
        super();
    }

    public AbstractAssetEntity(T asset) {
        super(asset);
        if (asset.getTenantId() != null) {
            this.tenantId = asset.getTenantId().getId();
        }
        if (asset.getCustomerId() != null) {
            this.customerId = asset.getCustomerId().getId();
        }
        if (asset.getAssetProfileId() != null) {
            this.assetProfileId = asset.getAssetProfileId().getId();
        }
        this.name = asset.getName();
        this.type = asset.getType();
        this.label = asset.getLabel();
        this.additionalInfo = asset.getAdditionalInfo();
        if (asset.getExternalId() != null) {
            this.externalId = asset.getExternalId().getId();
        }
        if (asset.getSectionIds() != null) {
            asset.getSectionIds().forEach(sectionId -> this.sectionIds.add(sectionId.getId()));
        }
    }

    public AbstractAssetEntity(AssetEntity assetEntity) {
        super(assetEntity);
        this.tenantId = assetEntity.getTenantId();
        this.customerId = assetEntity.getCustomerId();
        this.assetProfileId = assetEntity.getAssetProfileId();
        this.type = assetEntity.getType();
        this.name = assetEntity.getName();
        this.label = assetEntity.getLabel();
        this.additionalInfo = assetEntity.getAdditionalInfo();
        this.externalId = assetEntity.getExternalId();
        this.sectionIds = new LinkedHashSet<>(assetEntity.getSectionIds());
    }

    protected Asset toAsset() {
        Asset asset = new Asset(new AssetId(id));
        asset.setCreatedTime(createdTime);
        asset.setVersion(version);
        if (tenantId != null) {
            asset.setTenantId(TenantId.fromUUID(tenantId));
        }
        if (customerId != null) {
            asset.setCustomerId(new CustomerId(customerId));
        }
        if (assetProfileId != null) {
            asset.setAssetProfileId(new AssetProfileId(assetProfileId));
        }
        asset.setName(name);
        asset.setType(type);
        asset.setLabel(label);
        asset.setAdditionalInfo(additionalInfo);
        if (externalId != null) {
            asset.setExternalId(new AssetId(externalId));
        }
        if (sectionIds != null) {
            sectionIds.forEach(sectionId -> asset.getSectionIds().add(new SectionId(sectionId)));
        }
        return asset;
    }

}
