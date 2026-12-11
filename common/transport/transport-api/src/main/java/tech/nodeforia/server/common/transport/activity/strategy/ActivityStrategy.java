// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport.activity.strategy;

public interface ActivityStrategy {

    boolean onActivity();

    boolean onReportingPeriodEnd();

}
