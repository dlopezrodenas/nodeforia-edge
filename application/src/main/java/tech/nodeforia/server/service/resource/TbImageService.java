// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.resource;

import tech.nodeforia.server.common.data.ResourceExportData;
import tech.nodeforia.server.common.data.TbImageDeleteResult;
import tech.nodeforia.server.common.data.TbResource;
import tech.nodeforia.server.common.data.TbResourceInfo;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.dao.resource.ImageCacheKey;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface TbImageService {

    TbResourceInfo save(TbResource image, User user) throws Exception;

    TbResourceInfo save(TbResourceInfo imageInfo, TbResourceInfo oldImageInfo, User user);

    TbImageDeleteResult delete(TbResourceInfo imageInfo, User user, boolean force);

    String getETag(ImageCacheKey imageCacheKey);

    void putETag(ImageCacheKey imageCacheKey, String etag);

    void evictETags(ImageCacheKey imageCacheKey);

    TbResourceInfo importImage(ResourceExportData imageData, boolean checkExisting, SecurityUser user) throws Exception;

}
