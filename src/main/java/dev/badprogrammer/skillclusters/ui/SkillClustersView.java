package dev.badprogrammer.skillclusters.ui;

import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.ComponentEventListener;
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
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import dev.badprogrammer.base.ui.PageHeader;
import dev.badprogrammer.base.ui.Toast;
import dev.badprogrammer.skillclusters.DuplicateSkillClusterNameException;
import dev.badprogrammer.skillclusters.SkillClusterRow;
import dev.badprogrammer.skillclusters.SkillClusterService;

/**
 * The org's shared skill taxonomy: quick-add row above a list with rename and remove.
 */
@Route("skill-clusters")
@PageTitle("Skill Clusters")
public class SkillClustersView extends Div {

    private static final int    MAX_NAME_LENGTH = 100;
    private static final String NAME_REQUIRED   = "Skill cluster name is required.";

    private final SkillClusterService   service;
    private final TextField             newName       = new TextField("New skill cluster name");
    private final Grid<SkillClusterRow> grid          = new Grid<>();
    // Each row's Rename button by cluster id, so focus can return to it after a rename rebuilds the rows
    private final Map<Long, Button>     renameButtons = new HashMap<>();

    SkillClustersView(SkillClusterService service) {
        this.service = service;
        addClassName("hb-page");

        add(new PageHeader("Skill Clusters").eyebrow("Reference Data"));
        add(createQuickAdd(), createGrid());
        refresh();
    }

    /**
     * An icon-only row action. With no visible text, the tooltip is the sighted user's label and the aria-label (which
     * also names the row, as every row has the same icons) is the screen reader's.
     */
    private static Button rowAction(String icon, String action, SkillClusterRow row,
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
     * clears it, and so does any other message, as before.
     */
    private static void keepMissingNameErrorUntilNamed(TextField field) {
        field.addValueChangeListener(e -> {
            if (e.getValue()
                 .isBlank()) {
                if (NAME_REQUIRED.equals(field.getErrorMessage())) {
                    field.setInvalid(true);
                }
            } else {
                field.setInvalid(false);
                field.setErrorMessage("");
            }
        });
    }

    private static Span visuallyHidden(String text) {
        Span span = new Span(text);
        span.addClassName("hb-visually-hidden");
        return span;
    }

    private Div createQuickAdd() {
        newName.addClassName("hb-reserve-error");
        newName.setPlaceholder("e.g. Java + Spring Boot + REST");
        newName.setClearButtonVisible(true);
        newName.setAutofocus(true);
        newName.setWidthFull();
        newName.setMaxLength(MAX_NAME_LENGTH);
        newName.addKeyDownListener(Key.ENTER, e -> addCluster());
        // EAGER: the default only reports a change on blur/Enter, so the error would stay until the field is left
        newName.setValueChangeMode(ValueChangeMode.EAGER);
        keepMissingNameErrorUntilNamed(newName);

        Button add = new Button("Add skill cluster", new SvgIcon("icons/plus.svg"), e -> addCluster());
        add.addThemeVariants(ButtonVariant.PRIMARY);

        HorizontalLayout row = new HorizontalLayout(newName, add);
        row.setWidthFull();
        row.addClassName("hb-quick-add-row");
        row.setFlexGrow(1, newName);
        // Top-aligned, so an error message under the field doesn't push the button down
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
        grid.addColumn(SkillClusterRow::name)
            .setHeader("Name")
            .setFlexGrow(1);
        grid.addComponentColumn(this::createActions)
            .setHeader(visuallyHidden("Actions"))
            .setAutoWidth(true)
            .setFlexGrow(0);
        grid.setAllRowsVisible(true);
        grid.setEmptyStateText("No skill clusters yet. Add the first one above.");

        Div card = new Div(grid);
        card.addClassName("hb-card");
        return card;
    }

    private HorizontalLayout createActions(SkillClusterRow row) {
        Button rename = rowAction("icons/pencil.svg", "Rename", row, e -> openRenameDialog(row));
        rename.addThemeVariants(ButtonVariant.TERTIARY);
        renameButtons.put(row.id(), rename);
        Button remove = rowAction("icons/trash.svg", "Remove", row, e -> confirmRemove(row));
        remove.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.ERROR);
        return new HorizontalLayout(rename, remove);
    }

    private void addCluster() {
        String name = newName.getValue();
        if (name.isBlank()) {
            newName.setInvalid(true);
            newName.setErrorMessage(NAME_REQUIRED);
            newName.focus();
            return;
        }
        try {
            service.add(name);
        } catch (DuplicateSkillClusterNameException e) {
            newName.setInvalid(true);
            newName.setErrorMessage(e.getMessage());
            newName.focus();
            return;
        }
        newName.clear();
        newName.setInvalid(false);
        refresh();
        newName.focus();
        scrollToRow(name.strip());
        Toast.success("Added " + name.strip());
    }

    private void openRenameDialog(SkillClusterRow row) {
        Dialog    dialog = new Dialog("Rename skill cluster");
        TextField name   = new TextField("Name");
        name.addClassName("hb-reserve-error");
        name.setValue(row.name());
        // The field sets the dialog's width (an auto-sized dialog takes its content's). The separate max-width lets it
        // shrink on a phone; a percentage inside the width itself would collapse the dialog
        name.setWidth("24em");
        name.setMaxWidth("100%");
        name.setMaxLength(MAX_NAME_LENGTH);
        name.setValueChangeMode(ValueChangeMode.EAGER);
        keepMissingNameErrorUntilNamed(name);
        // A stray click outside must not throw away what was typed; Cancel and Escape still close it
        dialog.setCloseOnOutsideClick(false);
        Button save = new Button("Save", e -> {
            if (name.getValue()
                    .isBlank()) {
                name.setInvalid(true);
                name.setErrorMessage(NAME_REQUIRED);
                name.focus();
                return;
            }
            String newName = name.getValue()
                                 .strip();
            if (newName.equals(row.name())) {
                dialog.close();
                return;
            }
            try {
                service.rename(row.id(), newName);
            } catch (DuplicateSkillClusterNameException ex) {
                name.setInvalid(true);
                name.setErrorMessage(ex.getMessage());
                name.focus();
                return;
            }
            dialog.close();
            refresh();
            focusRenameButton(row.id());
            Toast.success("Renamed to " + newName);
        });
        save.addThemeVariants(ButtonVariant.PRIMARY);
        save.addClickShortcut(Key.ENTER);
        Button cancel = new Button("Cancel", e -> dialog.close());
        dialog.add(name);
        dialog.getFooter()
              .add(cancel, save);
        dialog.open();
        name.focus();
    }

    private void confirmRemove(SkillClusterRow row) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Remove skill cluster?");
        // Typographic quotes and apostrophe, spelled as escapes so the source encoding can't mangle them
        dialog.setText("\u201C" + row.name() + "\u201D will be removed from the taxonomy. This can\u2019t be undone.");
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
        renameButtons.clear();
        grid.setItems(service.findAll());
    }

    /**
     * Refreshing rebuilds the row buttons, so the one that opened the dialog is gone and focus would fall to the page.
     */
    private void focusRenameButton(long id) {
        afterRowsAreBuilt(id, Button::focus);
    }

    /**
     * The list is sorted by name, so a new cluster can land below the fold. Scrolls only if the row is off-screen.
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
                Button button = renameButtons.get(id);
                if (button != null) {
                    action.accept(button);
                }
            }));
    }

//    /**
//     * Focuses the quick-add field on load, on devices that can hover (a mouse or trackpad) only. On a phone or tablet
//     * focusing a field opens the on-screen keyboard over the list, and the browser scrolls past the page header.
//     * Vaadin's setAutofocus applies everywhere, so the check is done in the browser with the same media query the
//     * row-icon hover rule in page.css uses.
//     */
//    @Override
//    protected void onAttach(AttachEvent attachEvent) {
//        super.onAttach(attachEvent);
//        newName.getElement().executeJs("if (window.matchMedia('(any-hover: hover)').matches) this.focus()");
//    }
}
