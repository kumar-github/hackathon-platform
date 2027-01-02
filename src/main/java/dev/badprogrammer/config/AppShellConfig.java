package dev.badprogrammer.config;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.aura.Aura;

import java.util.Map;

@StyleSheet(value = Aura.STYLESHEET, layer = "aura")
@StyleSheet("styles.css")
public class AppShellConfig implements AppShellConfigurator {

    private static void preloadFont(AppShellSettings settings, String name) {
        settings.addLink("fonts/" + name + ".woff2",
                         Map.of("rel", "preload", "as", "font", "type", "font/woff2", "crossorigin", "anonymous"));
    }

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addFavIcon("icon", "icons/favicon.svg", "any");
        // The two fonts every page uses are found late (styles.css, then fonts.css, then the font): ask for them early
        preloadFont(settings, "inter-latin");
        preloadFont(settings, "manrope-latin");
    }
}
