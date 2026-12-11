// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.notification.rule;

import lombok.Data;
import tech.nodeforia.server.common.data.validation.NoXss;

import java.io.Serializable;

@Data
public class NotificationRuleConfig implements Serializable {

    @NoXss
    private String description;

}
