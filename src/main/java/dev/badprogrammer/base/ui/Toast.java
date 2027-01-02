package dev.badprogrammer.base.ui;

import com.vaadin.copilot.shaded.checkerframework.checker.units.qual.A;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

/**
 * The app's notifications, so every screen shows them the same way: top right, five seconds, dark card.
 */
public final class Toast {

    // A notification built with the constructor has duration 0 and never closes on its own
    private static final int DURATION_MS = 5_000;

    private Toast() {
    }

    /**
     * Confirms a completed action: a check glyph and the message, in the {@code SUCCESS} variant.
     */
    public static void success(String message) {
        var icon = new SvgIcon("icons/check-circle.svg");

        var layout = new HorizontalLayout(icon, new Span(message));
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setPadding(false);

        var notification = new Notification();
        // colored green
        notification.addThemeVariants(NotificationVariant.SUCCESS);
        notification.setPosition(Notification.Position.TOP_END);
        notification.setDuration(DURATION_MS);
        notification.add(layout);

        // open() adds the notification to the UI and removes it again after it closes, like Notification.show()
        notification.open();
    }
}
