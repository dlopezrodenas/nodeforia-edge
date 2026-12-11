// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data;

public interface HasImage extends HasTenantId, HasName {

    String getImage();

    void setImage(String image);

}
