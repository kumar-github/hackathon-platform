package dev.badprogrammer.venues.ui;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.ScrollIntoViewOption;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import dev.badprogrammer.base.ui.PageHeader;
import dev.badprogrammer.base.ui.Toast;
import dev.badprogrammer.venues.DuplicateVenueNameException;
import dev.badprogrammer.venues.VenueKind;
import dev.badprogrammer.venues.VenueRow;
import dev.badprogrammer.venues.VenueService;

/**
 * The org's reusable venues: quick-add row above a list with edit and remove.
 */
@Route("venues")
@PageTitle("Venues")
public class VenuesView extends Div {

    private static final int    MAX_TEXT_LENGTH = 100;
    private static final String NAME_REQUIRED   = "Venue name is required.";
    private static final String CITY_REQUIRED   = "City is required.";
    private static final String STATE_REQUIRED  = "State is required.";

    private final VenueService       service;
    private final TextField          newName     = new TextField("New venue name");
    private final Select<VenueKind>  newKind     = kindSelect();
    private final TextField          newCity     = new TextField("City");
    private final TextField          newState    = new TextField("State");
    private final Grid<VenueRow>     grid        = new Grid<>();
    // Each row's Edit button by venue id, so focus can return to it after an edit rebuilds the rows
    private final Map<Long, Button>  editButtons = new HashMap<>();

    VenuesView(VenueService service) {
        this.service = service;
        addClassName("hb-page");

        add(new PageHeader("Venues").eyebrow("Reference Data"));
        add(createQuickAdd(), createGrid());
        refresh();
    }

    /**
     * An icon-only row action. With no visible text, the tooltip is the sighted user's label and the aria-label (which
     * also names the row, as every row has the same icons) is the screen reader's.
     */
    private static Button rowAction(String icon, String action, VenueRow row,
                                    ComponentEventListener<ClickEvent<Button>> onClick) {
        Button button = new Button(new SvgIcon(icon), onClick);
        button.addClassName("hb-row-icon");
        button.setAriaLabel(action + " " + row.name());
        button.setTooltipText(action)
              .withPosition(Tooltip.TooltipPosition.TOP);
        return button;
    }

    /**
     * Vaadin re-validates a field on every value change and, with no constraints set, counts any value (even just
     * spaces) as valid, which would clear our "name is required" error. Put it back while the value is blank; real text
     * clears it, and so does any other message.
     */
    private static void keepMissingNameErrorUntilNamed(TextField field) {
        keepRequiredErrorUntilFilled(field, NAME_REQUIRED);
    }

    private static void keepRequiredErrorUntilFilled(TextField field, String message) {
        field.addValueChangeListener(e -> {
            if (e.getValue()
                 .isBlank()) {
                if (message.equals(field.getErrorMessage())) {
                    field.setInvalid(true);
                }
            } else {
                field.setInvalid(false);
                field.setErrorMessage("");
            }
        });
    }

    private static Select<VenueKind> kindSelect() {
        Select<VenueKind> select = new Select<>();
        select.setLabel("Kind");
        select.setItems(VenueKind.values());
        select.setItemLabelGenerator(VenueKind::label);
        select.setValue(VenueKind.COLLEGE);
        return select;
    }

    private static TextField optionalField(String label) {
        TextField field = new TextField(label);
        field.setMaxLength(MAX_TEXT_LENGTH);
        return field;
    }

    /**
     * Trimmed, with blank meaning "not given", the same way the service stores it.
     */
    private static @Nullable String normalized(String text) {
        return text.isBlank() ? null : text.strip();
    }

    /**
     * City and state are required for a college or an office, optional for a remote venue. Shows the required marker
     * to match, and drops an error that no longer applies once the kind is Remote.
     */
    private static void linkLocationToKind(Select<VenueKind> kind, TextField city, TextField state) {
        city.addClassName("hb-reserve-error");
        state.addClassName("hb-reserve-error");
        // EAGER, like the name: the default only reports a change on blur, so the error would wait for a tab-out
        city.setValueChangeMode(ValueChangeMode.EAGER);
        state.setValueChangeMode(ValueChangeMode.EAGER);
        keepRequiredErrorUntilFilled(city, CITY_REQUIRED);
        keepRequiredErrorUntilFilled(state, STATE_REQUIRED);
        Runnable sync = () -> {
            boolean required = kind.getValue()
                                   .requiresLocation();
            city.setRequiredIndicatorVisible(required);
            state.setRequiredIndicatorVisible(required);
            if (!required) {
                city.setInvalid(false);
                state.setInvalid(false);
            }
        };
        kind.addValueChangeListener(e -> sync.run());
        sync.run();
    }

    /**
     * Marks a missing city or state on the fields.
     *
     * @return whether the location is acceptable for the kind
     */
    private static boolean locationIsComplete(VenueKind kind, TextField city, TextField state) {
        if (!kind.requiresLocation()) {
            return true;
        }
        boolean cityGiven  = requireText(city, CITY_REQUIRED);
        boolean stateGiven = requireText(state, STATE_REQUIRED);
        return cityGiven && stateGiven;
    }

    /**
     * Checks the name and the location together, so every missing field shows its error at once, and puts the cursor
     * in the first one.
     *
     * @return whether the form may be saved
     */
    private static boolean formIsComplete(TextField name, Select<VenueKind> kind, TextField city, TextField state) {
        boolean nameGiven     = requireText(name, NAME_REQUIRED);
        boolean locationGiven = locationIsComplete(kind.getValue(), city, state);
        if (nameGiven && locationGiven) {
            return true;
        }
        for (TextField field : List.of(name, city, state)) {
            if (field.isInvalid()) {
                field.focus();
                break;
            }
        }
        return false;
    }

    private static boolean requireText(TextField field, String message) {
        if (!field.getValue()
                  .isBlank()) {
            return true;
        }
        field.setInvalid(true);
        field.setErrorMessage(message);
        return false;
    }

    private static Span visuallyHidden(String text) {
        Span span = new Span(text);
        span.addClassName("hb-visually-hidden");
        return span;
    }

    private Div createQuickAdd() {
        newName.addClassName("hb-reserve-error");
        newName.setRequiredIndicatorVisible(true);
        newName.setPlaceholder("e.g. JNTU Kakinada");
        newName.setClearButtonVisible(true);
        newName.setAutofocus(true);
        newName.addClassNames("hb-quick-add-field", "hb-quick-add-field-main");
        newName.setMaxLength(MAX_TEXT_LENGTH);
        newName.addKeyDownListener(Key.ENTER, e -> addVenue());
        // EAGER: the default only reports a change on blur/Enter, so the error would stay until the field is left
        newName.setValueChangeMode(ValueChangeMode.EAGER);
        keepMissingNameErrorUntilNamed(newName);

        // Sizes and wrapping live in page.css (hb-quick-add-row-multi)
        newKind.addClassName("hb-quick-add-field");
        newCity.addClassName("hb-quick-add-field");
        newCity.setMaxLength(MAX_TEXT_LENGTH);
        newCity.addKeyDownListener(Key.ENTER, e -> addVenue());
        newState.addClassName("hb-quick-add-field");
        newState.setMaxLength(MAX_TEXT_LENGTH);
        newState.addKeyDownListener(Key.ENTER, e -> addVenue());

        linkLocationToKind(newKind, newCity, newState);

        Button add = new Button("Add venue", new SvgIcon("icons/plus.svg"), e -> addVenue());
        add.addThemeVariants(ButtonVariant.PRIMARY);

        HorizontalLayout row = new HorizontalLayout(newName, newKind, newCity, newState, add);
        row.setWidthFull();
        row.addClassNames("hb-quick-add-row", "hb-quick-add-row-multi");
        // Top-aligned, so an error message under the name doesn't push the button down
        row.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.START);
        add.addClassName("hb-quick-add-button");

        Div card = new Div(row);
        card.addClassNames("hb-card", "hb-quick-add");
        return card;
    }

    private Div createGrid() {
        grid.addThemeVariants(GridVariant.NO_BORDER, GridVariant.WRAP_CELL_CONTENT);
        // Rows do nothing when selected (the actions are the row buttons), so don't offer a highlight that implies
        // they do
        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.addColumn(VenueRow::name)
            .setHeader("Name")
            .setFlexGrow(2);
        grid.addColumn(row -> row.kind()
                                 .label())
            .setHeader("Kind")
            .setFlexGrow(1);
        grid.addColumn(VenueRow::location)
            .setHeader("Location")
            .setFlexGrow(2);
        grid.addComponentColumn(this::createActions)
            .setHeader(visuallyHidden("Actions"))
            .setAutoWidth(true)
            .setFlexGrow(0)
            // On a narrow screen the data columns scroll sideways; Edit and Remove stay in view
            .setFrozenToEnd(true);
        grid.setAllRowsVisible(true);
        grid.setEmptyStateText("No venues yet. Add the first one above.");

        Div card = new Div(grid);
        card.addClassName("hb-card");
        return card;
    }

    private HorizontalLayout createActions(VenueRow row) {
        Button edit = rowAction("icons/pencil.svg", "Edit", row, e -> openEditDialog(row));
        edit.addThemeVariants(ButtonVariant.TERTIARY);
        editButtons.put(row.id(), edit);
        Button remove = rowAction("icons/trash.svg", "Remove", row, e -> confirmRemove(row));
        remove.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.ERROR);
        return new HorizontalLayout(edit, remove);
    }

    private void addVenue() {
        if (!formIsComplete(newName, newKind, newCity, newState)) {
            return;
        }
        String name = newName.getValue();
        try {
            service.add(name, newKind.getValue(), newCity.getValue(), newState.getValue());
        } catch (DuplicateVenueNameException e) {
            newName.setInvalid(true);
            newName.setErrorMessage(e.getMessage());
            newName.focus();
            return;
        }
        // Kind keeps its value: several venues of one kind are usually added in a row
        newName.clear();
        newCity.clear();
        newState.clear();
        newName.setInvalid(false);
        newCity.setInvalid(false);
        newState.setInvalid(false);
        refresh();
        newName.focus();
        scrollToRow(name.strip());
        Toast.success("Added " + name.strip());
    }

    private void openEditDialog(VenueRow row) {
        Dialog dialog = new Dialog("Edit venue");

        TextField name = new TextField("Name");
        name.addClassName("hb-reserve-error");
        name.setRequiredIndicatorVisible(true);
        name.setValue(row.name());
        name.setMaxLength(MAX_TEXT_LENGTH);
        name.setValueChangeMode(ValueChangeMode.EAGER);
        keepMissingNameErrorUntilNamed(name);
        Select<VenueKind> kind = kindSelect();
        kind.setValue(row.kind());
        TextField city = optionalField("City");
        city.setValue(row.city() == null ? "" : row.city());
        TextField state = optionalField("State");
        state.setValue(row.state() == null ? "" : row.state());

        linkLocationToKind(kind, city, state);

        // The fields set the dialog's width (an auto-sized dialog takes its content's). The separate max-width lets
        // them shrink on a phone; a percentage inside the width itself would collapse the dialog
        for (HasSize field : List.<HasSize>of(name, kind, city, state)) {
            field.setWidth("24em");
            field.setMaxWidth("100%");
        }
        VerticalLayout form = new VerticalLayout(name, kind, city, state);
        form.setPadding(false);
        // A stray click outside must not throw away what was typed; Cancel and Escape still close it
        dialog.setCloseOnOutsideClick(false);

        Button save = new Button("Save", e -> {
            if (!formIsComplete(name, kind, city, state)) {
                return;
            }
            String newName = name.getValue()
                                 .strip();
            String cityValue = city.getValue();
            String stateValue = state.getValue();
            boolean unchanged = newName.equals(row.name()) && kind.getValue() == row.kind()
                    && Objects.equals(normalized(cityValue), row.city())
                    && Objects.equals(normalized(stateValue), row.state());
            if (unchanged) {
                dialog.close();
                return;
            }
            try {
                service.update(row.id(), newName, kind.getValue(), cityValue, stateValue);
            } catch (DuplicateVenueNameException ex) {
                name.setInvalid(true);
                name.setErrorMessage(ex.getMessage());
                name.focus();
                return;
            }
            dialog.close();
            refresh();
            focusEditButton(row.id());
            Toast.success("Updated " + newName);
        });
        save.addThemeVariants(ButtonVariant.PRIMARY);
        save.addClickShortcut(Key.ENTER);
        Button cancel = new Button("Cancel", e -> dialog.close());
        dialog.add(form);
        dialog.getFooter()
              .add(cancel, save);
        dialog.open();
        name.focus();
    }

    private void confirmRemove(VenueRow row) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Remove venue?");
        // Typographic quotes and apostrophe, spelled as escapes so the source encoding can't mangle them
        dialog.setText("\u201C" + row.name() + "\u201D will be removed from the venues. This can\u2019t be undone.");
        dialog.setCancelable(true);
        dialog.setConfirmText("Remove");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            service.remove(row.id());
            Toast.success("Removed " + row.name());
            refresh();
            // The row, and the button that opened this dialog, are gone: keep the keyboard user near the top of the
            // page
            newName.focus();
        });
        dialog.open();
    }

    private void refresh() {
        editButtons.clear();
        grid.setItems(service.findAll());
    }

    /**
     * Refreshing rebuilds the row buttons, so the one that opened the dialog is gone and focus would fall to the page.
     */
    private void focusEditButton(long id) {
        afterRowsAreBuilt(id, Button::focus);
    }

    /**
     * The list is sorted by name, so a new venue can land below the fold. Scrolls only if the row is off-screen.
     */
    private void scrollToRow(String name) {
        grid.getListDataView()
            .getItems()
            .filter(row -> row.name()
                              .equals(name))
            .findFirst()
            .ifPresent(row -> afterRowsAreBuilt(row.id(),
                                                button -> button.scrollIntoView(ScrollIntoViewOption.Block.NEAREST)));
    }

    /**
     * The grid creates the new row buttons when it flushes, just before the response is sent, so anything that needs
     * one waits until then.
     */
    private void afterRowsAreBuilt(long id, Consumer<Button> action) {
        grid.getUI()
            .ifPresent(ui -> ui.beforeClientResponse(grid, context -> {
                Button button = editButtons.get(id);
                if (button != null) {
                    action.accept(button);
                }
            }));
    }
}
