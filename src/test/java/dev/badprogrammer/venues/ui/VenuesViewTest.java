package dev.badprogrammer.venues.ui;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialogLocator;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridLocator;
import com.vaadin.flow.component.grid.GridNoneSelectionModel;
import com.vaadin.flow.component.notification.NotificationLocator;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import dev.badprogrammer.venues.VenueKind;
import dev.badprogrammer.venues.VenueRow;
import dev.badprogrammer.venues.VenueService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class VenuesViewTest {

    @Autowired
    BrowserlessApplicationContext app;

    @Autowired
    VenueService service;

    BrowserlessUIContext admin;

    @BeforeEach
    void adminOpensVenues() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");
        service.add("Head Office", VenueKind.OFFICE, "Hyderabad", "Telangana");
        admin = app.newUser()
                   .newWindow();
        admin.navigate("venues", VenuesView.class);
    }

    @AfterEach
    void adminLeaves() {
        admin.getUser()
             .close();
    }

    @Test
    void admin_sees_the_venues_in_name_order() {
        assertThat(venueNames()).containsExactly("Head Office", "JNTU Kakinada");
    }

    @Test
    void admin_adds_a_venue_and_the_name_city_and_state_are_cleared_but_the_kind_stays() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("Andhra University");
        admin.find(Select.class)
             .single()
             .setValue(VenueKind.COLLEGE);
        admin.findTextField()
             .withLabel("City")
             .setValue("Visakhapatnam");
        admin.findTextField()
             .withLabel("State")
             .setValue("Andhra Pradesh");
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).containsExactly("Andhra University", "Head Office", "JNTU Kakinada");
        assertThat(admin.findGrid(VenueRow.class)
                        .getRow(0)
                        .location()).isEqualTo("Visakhapatnam, Andhra Pradesh");
        assertThat(admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent()
                        .getValue()).isEmpty();
        assertThat(admin.findTextField()
                        .withLabel("City")
                        .getComponent()
                        .getValue()).isEmpty();
        assertThat(admin.find(NotificationLocator::new)
                        .exists()).as("a toast")
                                  .isTrue();
    }

    @Test
    void admin_who_adds_a_college_without_a_city_or_state_is_told_both_are_needed() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("Andhra University");
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).hasSize(2);
        assertThat(admin.findTextField()
                        .withLabel("City")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("City is required.");
        assertThat(admin.findTextField()
                        .withLabel("State")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("State is required.");
    }

    @Test
    void admin_who_adds_with_nothing_filled_in_sees_every_missing_field_at_once() {
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).hasSize(2);
        assertThat(admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("Venue name is required.");
        assertThat(admin.findTextField()
                        .withLabel("City")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("City is required.");
        assertThat(admin.findTextField()
                        .withLabel("State")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("State is required.");
    }

    @Test
    void every_text_field_reports_each_keystroke_so_errors_clear_while_typing() {
        // browserless setValue() fires the listener whatever the mode, so the mode itself is what must be asserted
        assertThat(admin.find(TextField.class)
                        .all()).hasSize(3)
                               .allSatisfy(field -> assertThat(field.getValueChangeMode()).isEqualTo(
                                       ValueChangeMode.EAGER));
    }

    @Test
    void name_carries_the_required_marker_but_kind_does_not_because_it_always_has_a_value() {
        assertThat(admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent()
                        .isRequiredIndicatorVisible()).isTrue();
        assertThat(admin.find(Select.class)
                        .single()
                        .isRequiredIndicatorVisible()).isFalse();
    }

    @Test
    void the_city_error_clears_once_there_is_text() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("Andhra University");
        admin.findButton()
             .withText("Add venue")
             .click();

        admin.findTextField()
             .withLabel("City")
             .setValue("Visakhapatnam");

        assertThat(admin.findTextField()
                        .withLabel("City")
                        .getComponent()
                        .isInvalid()).isFalse();
    }

    @Test
    void city_and_state_are_marked_required_for_a_college_and_not_for_a_remote_venue() {
        var city = admin.findTextField()
                        .withLabel("City")
                        .getComponent();
        assertThat(city.isRequiredIndicatorVisible()).isTrue();

        admin.find(Select.class)
             .single()
             .setValue(VenueKind.REMOTE);

        assertThat(city.isRequiredIndicatorVisible()).isFalse();
    }

    @Test
    void admin_adds_a_remote_venue_without_a_city_or_state() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("Vijayawada \u2014 Remote");
        admin.find(Select.class)
             .single()
             .setValue(VenueKind.REMOTE);
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).contains("Vijayawada \u2014 Remote")
                                .hasSize(3);
    }

    @Test
    void switching_to_remote_drops_a_city_error_that_no_longer_applies() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("Andhra University");
        admin.findButton()
             .withText("Add venue")
             .click();

        admin.find(Select.class)
             .single()
             .setValue(VenueKind.REMOTE);

        assertThat(admin.findTextField()
                        .withLabel("City")
                        .getComponent()
                        .isInvalid()).isFalse();
    }

    @Test
    void admin_who_adds_an_existing_venue_is_told_it_exists() {
        admin.findTextField()
             .withLabel("New venue name")
             .setValue("jntu kakinada");
        admin.findTextField()
             .withLabel("City")
             .setValue("Kakinada");
        admin.findTextField()
             .withLabel("State")
             .setValue("Andhra Pradesh");
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).hasSize(2);
        assertThat(admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent()
                        .getErrorMessage()).contains("already exists");
    }

    @Test
    void admin_who_adds_without_a_name_is_told_what_is_needed() {
        admin.findButton()
             .withText("Add venue")
             .click();

        assertThat(venueNames()).hasSize(2);
        assertThat(admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("Venue name is required.");
    }

    @Test
    void the_missing_name_error_stays_while_the_field_holds_only_spaces_and_clears_once_there_is_text() {
        admin.findButton()
             .withText("Add venue")
             .click();
        var field = admin.findTextField()
                         .withLabel("New venue name");

        field.setValue("   ");
        assertThat(field.getComponent()
                        .isInvalid()).isTrue();

        field.setValue("Go");
        assertThat(field.getComponent()
                        .isInvalid()).isFalse();
    }

    @Test
    void grid_rows_cannot_be_selected_because_selecting_one_does_nothing() {
        assertThat(admin.find(Grid.class)
                        .single()
                        .getSelectionModel()).isInstanceOf(GridNoneSelectionModel.class);
    }

    @Test
    void row_actions_are_icon_buttons_that_carry_the_hover_class() {
        var actions = admin.find(Button.class, admin.findGrid(VenueRow.class)
                                                    .getCellComponent(0, 3))
                           .all();

        assertThat(actions).hasSize(2)
                           .allSatisfy(button -> {
                               assertThat(button.getClassNames()).contains("hb-row-icon");
                               assertThat(button.getText()).isEmpty();
                               assertThat(button.getIcon()).isNotNull();
                           });
    }

    @Test
    void quick_add_name_field_reports_every_keystroke_and_has_focus_on_load() {
        var name = admin.findTextField()
                        .withLabel("New venue name")
                        .getComponent();

        assertThat(name.getValueChangeMode()).isEqualTo(ValueChangeMode.EAGER);
        assertThat(name.isAutofocus()).isTrue();
    }

    @Test
    void edit_dialog_fields_keep_a_fixed_width_and_may_shrink_on_a_phone() {
        clickOnRow("JNTU Kakinada", "Edit");

        var name = dialogTextField("Name");
        // The width must stay a plain length: a percentage here collapses the dialog to the field's default width
        assertThat(name.getWidth()).isEqualTo("24em");
        assertThat(name.getMaxWidth()).isEqualTo("100%");
    }

    @Test
    void edit_dialog_starts_with_the_venues_current_values() {
        clickOnRow("JNTU Kakinada", "Edit");

        assertThat(dialogTextField("Name").getValue()).isEqualTo("JNTU Kakinada");
        assertThat(dialogTextField("City").getValue()).isEqualTo("Kakinada");
        assertThat(dialogTextField("State").getValue()).isEqualTo("Andhra Pradesh");
        assertThat(dialogKind().getValue()).isEqualTo(VenueKind.COLLEGE);
    }

    @Test
    void edit_dialog_does_not_close_when_the_admin_clicks_outside_it() {
        clickOnRow("JNTU Kakinada", "Edit");

        assertThat(admin.find(Dialog.class)
                        .single()
                        .isCloseOnOutsideClick()).isFalse();
    }

    @Test
    void admin_edits_a_venue_and_gets_a_toast() {
        clickOnRow("Head Office", "Edit");
        dialogTextField("Name").setValue("Hyderabad Office");
        dialogKind().setValue(VenueKind.OFFICE);
        dialogTextField("City").setValue("Hyderabad");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(venueNames()).containsExactly("Hyderabad Office", "JNTU Kakinada");
        assertThat(admin.findGrid(VenueRow.class)
                        .getRow(0)
                        .location()).isEqualTo("Hyderabad, Telangana");
        assertThat(admin.findButton()
                        .withText("Save")
                        .exists()).as("edit dialog is closed")
                                  .isFalse();
        assertThat(admin.find(NotificationLocator::new)
                        .exists()).as("a toast")
                                  .isTrue();
    }

    @Test
    void admin_who_saves_without_changing_anything_gets_no_toast() {
        List<String> before = venueNames();

        clickOnRow("JNTU Kakinada", "Edit");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(venueNames()).isEqualTo(before);
        assertThat(admin.findButton()
                        .withText("Save")
                        .exists()).as("edit dialog is closed")
                                  .isFalse();
        assertThat(admin.find(NotificationLocator::new)
                        .exists()).as("a toast")
                                  .isFalse();
    }

    @Test
    void admin_who_edits_to_another_venues_name_is_told_it_exists() {
        clickOnRow("Head Office", "Edit");
        dialogTextField("Name").setValue("jntu kakinada");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(dialogTextField("Name").getErrorMessage()).contains("already exists");
        assertThat(venueNames()).contains("Head Office");
    }

    @Test
    void admin_who_clears_the_city_of_a_college_is_told_it_is_needed() {
        clickOnRow("JNTU Kakinada", "Edit");
        dialogTextField("City").setValue("");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(dialogTextField("City").getErrorMessage()).isEqualTo("City is required.");
        assertThat(admin.findGrid(VenueRow.class)
                        .getRow(1)
                        .city()).isEqualTo("Kakinada");
    }

    @Test
    void admin_who_empties_the_name_and_the_city_in_the_edit_dialog_sees_both_errors() {
        clickOnRow("JNTU Kakinada", "Edit");
        dialogTextField("Name").setValue("");
        dialogTextField("City").setValue("");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(dialogTextField("Name").getErrorMessage()).isEqualTo("Venue name is required.");
        assertThat(dialogTextField("City").getErrorMessage()).isEqualTo("City is required.");
        assertThat(dialogTextField("State").isInvalid()).isFalse();
    }

    @Test
    void edit_dialog_marks_name_city_and_state_as_required_for_a_college_but_not_kind() {
        clickOnRow("JNTU Kakinada", "Edit");

        assertThat(dialogTextField("Name").isRequiredIndicatorVisible()).isTrue();
        assertThat(dialogKind().isRequiredIndicatorVisible()).isFalse();
        assertThat(dialogTextField("City").isRequiredIndicatorVisible()).isTrue();
        assertThat(dialogTextField("State").isRequiredIndicatorVisible()).isTrue();
    }

    @Test
    void admin_who_cancels_an_edit_changes_nothing() {
        List<String> before = venueNames();

        clickOnRow("JNTU Kakinada", "Edit");
        dialogTextField("Name").setValue("Something else");
        admin.findButton()
             .withText("Cancel")
             .click();

        assertThat(venueNames()).isEqualTo(before);
    }

    @Test
    void admin_removes_a_venue_after_confirming() {
        clickOnRow("JNTU Kakinada", "Remove");

        ConfirmDialogLocator confirm = admin.find(ConfirmDialogLocator::new);
        assertThat(confirm.getHeader()).isEqualTo("Remove venue?");
        assertThat(confirm.getText()).contains("\u201CJNTU Kakinada\u201D")
                                     .contains("can\u2019t be undone");
        confirm.confirm();

        assertThat(venueNames()).containsExactly("Head Office");
    }

    @Test
    void admin_who_cancels_a_removal_keeps_the_venue() {
        clickOnRow("JNTU Kakinada", "Remove");
        admin.find(ConfirmDialogLocator::new)
             .cancel();

        assertThat(venueNames()).hasSize(2)
                                .contains("JNTU Kakinada");
    }

    // The dialog's fields share labels with the quick-add row, so they are looked up inside the dialog
    private TextField dialogTextField(String label) {
        return admin.find(TextField.class, admin.find(Dialog.class)
                                                .single())
                    .withLabel(label)
                    .single();
    }

    @SuppressWarnings("unchecked")
    private Select<VenueKind> dialogKind() {
        return admin.find(Select.class, admin.find(Dialog.class)
                                             .single())
                    .single();
    }

    private void clickOnRow(String venueName, String action) {
        int row = venueNames().indexOf(venueName);
        assertThat(row).as("row of " + venueName)
                       .isGreaterThanOrEqualTo(0);
        // The row actions are icon-only, so they are found by the aria-label that names action and row
        admin.find(Button.class, admin.findGrid(VenueRow.class)
                                      .getCellComponent(row, 3))
             .withAriaLabel(action + " " + venueName)
             .single()
             .click();
    }

    private List<String> venueNames() {
        GridLocator<VenueRow> grid = admin.findGrid(VenueRow.class);
        return IntStream.range(0, grid.size())
                        .mapToObj(grid::getRow)
                        .map(VenueRow::name)
                        .toList();
    }
}
