// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.ai;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.ai.AiModel;

public interface TbAiModelService {

    AiModel save(AiModel model, User user);

    boolean delete(AiModel model, User user);

}
