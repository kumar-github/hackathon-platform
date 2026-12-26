package dev.badprogrammer.base.ui;

import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * The app's notifications, so every screen shows them the same way: top right, five seconds, dark card.
 */
public final class Toast {

    private static final int DURATION_MS = 5000;

    private Toast() {
    }

    /**
     * Confirms a completed action: a check glyph and the message, in the {@code SUCCESS} variant.
     */
    public static Notification success(String message) {
        Icon glyph = VaadinIcon.CHECK_CIRCLE.create();
        glyph.addClassName("hb-toast-glyph");

        HorizontalLayout content = new HorizontalLayout(glyph, new Span(message));
        content.setAlignItems(FlexComponent.Alignment.CENTER);
        content.setPadding(false);

        Notification notification = new Notification(content);
        notification.setPosition(Notification.Position.TOP_END);
        notification.setDuration(DURATION_MS);
        notification.addThemeVariants(NotificationVariant.SUCCESS);
        // open() adds the notification to the UI and removes it again after it closes, like Notification.show()
        notification.open();
        return notification;
    }
}
