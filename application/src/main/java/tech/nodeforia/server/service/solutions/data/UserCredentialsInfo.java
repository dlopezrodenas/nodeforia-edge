// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data;

import lombok.Data;

@Data
public class UserCredentialsInfo {

    String name;
    String login;
    String password;
    String customerName;

}
