// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.dictionary;


import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.model.sqlts.dictionary.KeyDictionaryEntry;

public interface KeyDictionaryDao {

    Integer getOrSaveKeyId(String strKey);

    String getKey(Integer keyId);

    PageData<KeyDictionaryEntry> findAll(PageLink pageLink);
}
