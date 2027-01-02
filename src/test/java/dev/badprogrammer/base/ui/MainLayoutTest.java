package dev.badprogrammer.base.ui;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.RouterLink;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.badprogrammer.hackathoncore.ui.HackathonsView;
import dev.badprogrammer.venues.ui.VenuesView;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class MainLayoutTest {

    @Autowired
    BrowserlessApplicationContext app;

    @Test
    void sidebar_lists_the_destinations_in_order_with_hackathons_as_home() {
        BrowserlessUIContext window = app.newUser()
                                         .newWindow();
        try {
            window.navigate("", HackathonsView.class);

            assertThat(window.find(SideNavItem.class)
                             .all()).extracting(SideNavItem::getLabel)
                                    .containsExactly("Hackathons", "Skill Clusters", "Venues", "Panel Directory",
                                                     "Stage Types", "Rubric Templates", "Problem Statement Library");
        } finally {
            window.getUser()
                  .close();
        }
    }

    @Test
    void brand_links_home_and_template_libraries_explain_their_clone_badge() {
        BrowserlessUIContext window = app.newUser()
                                         .newWindow();
        try {
            window.navigate("venues", VenuesView.class);

            RouterLink brand = window.find(RouterLink.class)
                                     .all()
                                     .getFirst();
            assertThat(brand.getElement()
                            .getTextRecursively()).endsWith("Hackathon Platform");
            assertThat(brand.getHref()).isEmpty();

            assertThat(window.find(SideNavItem.class)
                             .all()).filteredOn(item -> item.getLabel()
                                                            .matches("Rubric Templates|Problem Statement Library"))
                                    .hasSize(2)
                                    .allSatisfy(item -> assertThat(item.getTooltip()
                                                                       .getText()).contains("clone"));
        } finally {
            window.getUser()
                  .close();
        }
    }

    @Test
    void screens_that_are_not_built_yet_are_tagged_soon() {
        BrowserlessUIContext window = app.newUser()
                                         .newWindow();
        try {
            window.navigate("venues", VenuesView.class);

            var tagged = window.find(SideNavItem.class)
                               .all()
                               .stream()
                               .filter(item -> item.getSuffixComponent() instanceof Badge badge && badge.getText()
                                                                                                        .equals("Soon"))
                               .map(SideNavItem::getLabel)
                               .toList();

            assertThat(tagged).containsExactly("Hackathons", "Panel Directory", "Stage Types", "Rubric Templates",
                                               "Problem Statement Library")
                              .doesNotContain("Skill Clusters", "Venues");
        } finally {
            window.getUser()
                  .close();
        }
    }
}
