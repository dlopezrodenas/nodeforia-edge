// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.asset;

import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.NameConflictStrategy;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.AssetId;
import tech.nodeforia.server.common.data.id.TenantId;

public interface TbAssetService {

    Asset save(Asset asset, User user) throws Exception;

    Asset save(Asset asset, NameConflictStrategy nameConflictStrategy, User user) throws Exception;

    void delete(Asset asset, User user);

    Asset assignAssetToCustomer(TenantId tenantId, AssetId assetId, Customer customer, User user) throws ThingsboardException;

    Asset unassignAssetToCustomer(TenantId tenantId, AssetId assetId, Customer customer, User user) throws ThingsboardException;

    Asset assignAssetToPublicCustomer(TenantId tenantId, AssetId assetId, User user) throws ThingsboardException;

    Asset assignAssetToEdge(TenantId tenantId, AssetId assetId, Edge edge, User user) throws ThingsboardException;

    Asset unassignAssetFromEdge(TenantId tenantId, Asset asset, Edge edge, User user) throws ThingsboardException;

}
