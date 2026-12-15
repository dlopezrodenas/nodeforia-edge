// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ui;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.queue.util.TbCoreComponent;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

@Slf4j
@Service
@TbCoreComponent
public class UiBrandingService {

    private static final String PREFIX = "ui.branding.";
    private static final Pattern TEXT = Pattern.compile("[^<>\\p{Cntrl}]+");
    private static final Pattern COLOR = Pattern.compile("#(?:[0-9a-fA-F]{3,4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})");
    private static final Pattern SYMBOL = Pattern.compile("(?:mdi:)?[a-z0-9_-]+");

    @Getter
    private final UiBrandingSettings settings;

    public UiBrandingService(@Value("${ui.branding.config-file:${UI_BRANDING_CONFIG_FILE:./nodeforia.yml}}") String configFile) {
        var loader = new YamlPropertySourceLoader();
        List<PropertySource<?>> defaults;
        try {
            defaults = loader.load("brandingDefaults", new ClassPathResource("branding/nodeforia.yml"));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load bundled UI branding defaults", e);
        }
        settings = resolve(defaults, loadOperatorConfig(loader, configFile));
    }

    private static List<PropertySource<?>> loadOperatorConfig(YamlPropertySourceLoader loader, String configFile) {
        if (configFile.isBlank()) {
            return List.of();
        }
        try {
            Path path = Path.of(configFile);
            if (Files.isRegularFile(path)) {
                return loader.load("operatorBranding", new FileSystemResource(path));
            }
        } catch (IOException | RuntimeException e) {
            log.warn("Cannot read the optional UI branding file; using bundled defaults");
        }
        return List.of();
    }

    private static UiBrandingSettings resolve(List<PropertySource<?>> defaults, List<PropertySource<?>> overrides) {
        // Read exact keys and literal strings. Neither file is added to the application Environment.
        return new UiBrandingSettings(
                setting(defaults, overrides, "platform-name", TEXT.asMatchPredicate()),
                setting(defaults, overrides, "html-title", TEXT.asMatchPredicate()),
                new UiBrandingSettings.Assets(
                        setting(defaults, overrides, "assets.logo-main", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.logo-light", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.logo-dark", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.icon-small", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.favicon", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.symbol-icon", SYMBOL.asMatchPredicate()),
                        setting(defaults, overrides, "assets.login-background", UiBrandingService::isAsset),
                        setting(defaults, overrides, "assets.app-background", UiBrandingService::isAsset)),
                new UiBrandingSettings.Colors(
                        setting(defaults, overrides, "colors.primary", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.secondary", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.accent", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.background", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.text", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.sidebar", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.header", COLOR.asMatchPredicate()),
                        setting(defaults, overrides, "colors.button", COLOR.asMatchPredicate())),
                new UiBrandingSettings.ExternalUrls(
                        setting(defaults, overrides, "external-urls.main-web", UiBrandingService::isWebUrl),
                        setting(defaults, overrides, "external-urls.documentation", UiBrandingService::isWebUrl),
                        setting(defaults, overrides, "external-urls.support", UiBrandingService::isWebUrl),
                        setting(defaults, overrides, "external-urls.corporate", UiBrandingService::isWebUrl),
                        setting(defaults, overrides, "external-urls.github", UiBrandingService::isWebUrl)));
    }

    private static String setting(List<PropertySource<?>> defaults, List<PropertySource<?>> overrides, String key, Predicate<String> valid) {
        String value = readString(overrides, PREFIX + key);
        if (!value.isEmpty() && !value.contains("${") && valid.test(value)) {
            return value;
        }
        return readString(defaults, PREFIX + key);
    }

    private static String readString(List<PropertySource<?>> sources, String key) {
        for (int i = sources.size() - 1; i >= 0; i--) {
            Object value = sources.get(i).getProperty(key);
            if (value != null) {
                return value instanceof String text ? text.strip() : "";
            }
        }
        return "";
    }

    private static boolean isAsset(String value) {
        return isUri(value, true);
    }

    private static boolean isWebUrl(String value) {
        return isUri(value, false);
    }

    private static boolean isUri(String value, boolean allowRelative) {
        try {
            URI uri = URI.create(value);
            if (uri.isAbsolute()) {
                return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                        && uri.getHost() != null && uri.getRawUserInfo() == null;
            }
            return allowRelative && !value.startsWith("//") && uri.getRawAuthority() == null && !uri.getRawPath().isEmpty();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
