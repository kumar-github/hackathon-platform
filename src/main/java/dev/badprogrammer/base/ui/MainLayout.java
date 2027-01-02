package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.RouterLink;

import dev.badprogrammer.hackathoncore.ui.HackathonsView;
import dev.badprogrammer.skillclusters.ui.SkillClustersView;
import dev.badprogrammer.venues.ui.VenuesView;

/**
 * The shared shell of every view: the sidebar navigation and the sticky top bar.
 */
@Layout
public final class MainLayout extends AppLayout {

    MainLayout() {
        setPrimarySection(Section.DRAWER);
        addClassName("hb-shell");
        addToDrawer(createBrand(), createHomeNav(), createReferenceDataNav());
        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Toggle navigation");
        addToNavbar(toggle, createIdentityBadge());
    }

    private static SvgIcon icon(String name) {
        return new SvgIcon("icons/nav/" + name + ".svg");
    }

    /**
     * An icon in the shared 20x20 alignment box, so icons of different natural shapes sit centered on a common
     * footprint regardless of their own geometry.
     */
    private static Component navIcon(String name) {
        var wrapper = new Div(icon(name));
        wrapper.addClassName("hb-navicowrap");
        return wrapper;
    }

    /**
     * An icon with the clone badge that marks a clone-then-edit template library.
     */
    private static Component templateIcon(String name) {
        var badge = new Span(icon("clone"));
        badge.addClassName("hb-clonebadge");
        badge.getElement()
             .setAttribute("aria-hidden", "true");
        var wrapper = new Div(icon(name), badge);
        wrapper.addClassName("hb-navicowrap");
        return wrapper;
    }

    /**
     * A nav item for a clone-then-edit template library. The clone badge on its icon is only a picture, so the same
     * meaning is also given as a tooltip, which is announced to assistive technology and shown on hover and keyboard
     * focus.
     */
    /**
     * Tags a nav item "Soon" while its screen is still a {@link PlaceholderView}, so a placeholder doesn't look like a
     * working screen. The tag disappears by itself once the view stops extending {@code PlaceholderView}.
     */
    private static SideNavItem navItem(String label, Class<? extends Component> view, Component icon) {
        var item = new SideNavItem(label, view, icon);
        if (PlaceholderView.class.isAssignableFrom(view)) {
            item.setSuffixComponent(new Badge("Soon"));
        }
        return item;
    }

    private static SideNavItem templateItem(String label, Class<? extends Component> view, String iconName) {
        var item = navItem(label, view, templateIcon(iconName));
        item.setTooltipText("A template library: clone a template, then edit your copy");
        return item;
    }

    private Component createBrand() {
        var mark = new Span("H");
        mark.addClassName("hb-brandmark");
        mark.getElement()
            .setAttribute("aria-hidden", "true");
        // The brand is a link home, like on most sites; the mark is decorative, so the link's name is the app's name
        var brand = new RouterLink(HackathonsView.class);
        brand.add(mark, new Span("Hackathon Platform"));
        brand.addClassName("hb-brand");
        return brand;
    }

    private SideNav createHomeNav() {
        var nav = new SideNav();
        nav.getElement()
           .setAttribute("aria-label", "Main");
        nav.addItem(navItem("Hackathons", HackathonsView.class, navIcon("hackathons")));
        return nav;
    }

    private SideNav createReferenceDataNav() {
        var nav = new SideNav("Reference Data");
        nav.addItem(navItem("Skill Clusters", SkillClustersView.class, navIcon("skill-clusters")),
                    navItem("Venues", VenuesView.class, navIcon("venues")),
                    navItem("Panel Directory", PanelDirectoryView.class, navIcon("panel-directory")),
                    navItem("Stage Types", StageTypesView.class, navIcon("stage-types")),
                    templateItem("Rubric Templates", RubricTemplatesView.class, "rubric-templates"),
                    templateItem("Problem Statement Library", ProblemStatementLibraryView.class,
                                 "problem-statement-library"));
        return nav;
    }

    private Component createIdentityBadge() {
        var dot = new Span();
        dot.addClassName("hb-identity-dot");
        var badge = new Div(dot, new Span("Admin"));
        badge.addClassName("hb-identity");
        return badge;
    }
}
