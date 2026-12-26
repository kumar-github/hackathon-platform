package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;

/**
 * A page with a title only, for screens that are not built yet.
 */
public abstract class PlaceholderView extends Div {

    protected PlaceholderView(String title) {
        addClassName("hb-page");
        add(new H1(title), new Paragraph("This screen is not built yet."));
    }
}
