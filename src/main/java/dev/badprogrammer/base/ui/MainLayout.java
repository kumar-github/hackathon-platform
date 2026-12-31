package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import dev.badprogrammer.hackathoncore.ui.HackathonsView;
import dev.badprogrammer.skillclusters.ui.SkillClustersView;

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
        var wrapper = new Div(icon(name), badge);
        wrapper.addClassName("hb-navicowrap");
        return wrapper;
    }

    private Component createBrand() {
        var mark = new Span("H");
        mark.addClassName("hb-brandmark");
        mark.getElement().setAttribute("aria-hidden", "true");
        var brand = new Div(mark, new Span("Hackathon Platform"));
        brand.addClassName("hb-brand");
        return brand;
    }

    private SideNav createHomeNav() {
        var nav = new SideNav();
        nav.getElement().setAttribute("aria-label", "Main");
        nav.addItem(new SideNavItem("Hackathons", HackathonsView.class, navIcon("hackathons")));
        return nav;
    }

    private SideNav createReferenceDataNav() {
        var nav = new SideNav("Reference Data");
        nav.addItem(new SideNavItem("Skill Clusters", SkillClustersView.class, navIcon("skill-clusters")),
                new SideNavItem("Venues", VenuesView.class, navIcon("venues")),
                new SideNavItem("Panel Directory", PanelDirectoryView.class, navIcon("panel-directory")),
                new SideNavItem("Stage Types", StageTypesView.class, navIcon("stage-types")),
                new SideNavItem("Rubric Templates", RubricTemplatesView.class, templateIcon("rubric-templates")),
                new SideNavItem("Problem Statement Library", ProblemStatementLibraryView.class,
                        templateIcon("problem-statement-library")));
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
