package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.html.Div;

/**
 * A page with a header only, for screens that are not built yet.
 */
public abstract class PlaceholderView extends Div {

    protected PlaceholderView(String title) {
        addClassName("hb-page");
        add(new PageHeader(title, "This screen is not built yet."));
    }
}
