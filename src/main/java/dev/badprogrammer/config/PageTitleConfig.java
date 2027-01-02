package dev.badprogrammer.config;

import com.vaadin.flow.router.PageTitleGenerator;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gives every browser tab the same title shape, "Skill Clusters · Hackathon Platform", so several open tabs of the app
 * can be told apart and each still says which app it belongs to. The view's own {@code @PageTitle} is the first part.
 */
@Configuration(proxyBeanMethods = false)
class PageTitleConfig {

    static final String APP_NAME = "Hackathon Platform";

    @Bean
    PageTitleGenerator pageTitleGenerator() {
        return context -> context.value() == null || context.value()
                                                            .isBlank() ? APP_NAME : context.value() + " · " + APP_NAME;
    }
}
