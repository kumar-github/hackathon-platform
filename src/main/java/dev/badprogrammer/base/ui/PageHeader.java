package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;

/** The heading of a page: title and description, with an optional action on the right. */
public class PageHeader extends Div {

    public PageHeader(String title, String description) {
        addClassName("hb-page-header");
        add(new Div(new H1(title), new Paragraph(description)));
    }

    public PageHeader(String title, String description, Component action) {
        this(title, description);
        add(action);
    }
}
