// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ui;

/** Public presentation settings shared by the login and authenticated UI. */
public record UiBrandingSettings(String platformName, String htmlTitle, Assets assets, Colors colors, ExternalUrls externalUrls) {

    public record Assets(String logoMain, String logoLight, String logoDark, String iconSmall, String favicon,
                         String symbolIcon, String loginBackground, String appBackground) {
    }

    public record Colors(String primary, String secondary, String accent, String background,
                         String text, String sidebar, String header, String button) {
    }

    public record ExternalUrls(String mainWeb, String documentation, String support, String corporate, String github) {
    }
}
