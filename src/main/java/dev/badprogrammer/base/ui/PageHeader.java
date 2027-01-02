package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.SvgIcon;

/**
 * The heading of a page: title, with an optional description, eyebrow above, icon beside and action on the right.
 */
public class PageHeader extends Div {

    private final Div text = new Div();
    private final H1  title;

    public PageHeader(String title) {
        addClassName("hb-page-header");
        this.title = new H1(title);
        text.add(this.title);
        add(text);
    }

    public PageHeader(String title, String description) {
        this(title);
        text.add(new Paragraph(description));
    }

    public PageHeader(String title, String description, Component action) {
        this(title, description);
        add(action);
    }

    /**
     * A small muted label above the title that names the section the page belongs to.
     */
    public PageHeader eyebrow(String eyebrow) {
        Div label = new Div(eyebrow);
        label.addClassName("hb-eyebrow");
        text.addComponentAsFirst(label);
        return this;
    }

    /**
     * A small muted glyph beside the title, from an SVG under the web root, such as {@code icons/x.svg}.
     */
    public PageHeader icon(String svgPath) {
        title.add(new SvgIcon(svgPath));
        return this;
    }
}
