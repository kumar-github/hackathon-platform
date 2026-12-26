package dev.badprogrammer.base.ui;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.sidenav.SideNavItem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.badprogrammer.hackathoncore.ui.HackathonsView;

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
}
