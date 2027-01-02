package dev.badprogrammer.skillclusters.ui;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialogLocator;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridLocator;
import com.vaadin.flow.component.grid.GridNoneSelectionModel;
import com.vaadin.flow.component.notification.NotificationLocator;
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

import dev.badprogrammer.skillclusters.SkillClusterRow;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class SkillClustersViewTest {

    @Autowired
    BrowserlessApplicationContext app;

    BrowserlessUIContext admin;

    @BeforeEach
    void adminOpensSkillClusters() {
        admin = app.newUser()
                   .newWindow();
        admin.navigate("skill-clusters", SkillClustersView.class);
    }

    @AfterEach
    void adminLeaves() {
        admin.getUser()
             .close();
    }

    @Test
    void admin_sees_the_whole_taxonomy() {
        assertThat(clusterNames()).hasSize(12)
                                  .contains("Java + SQL", "React + Node.js");
    }

    @Test
    void admin_adds_a_cluster_and_the_field_is_cleared() {
        admin.findTextField()
             .withLabel("New skill cluster name")
             .setValue("Go + gRPC");
        admin.findButton()
             .withText("Add skill cluster")
             .click();

        assertThat(clusterNames()).hasSize(13)
                                  .containsSequence("C# + Angular", "Go + gRPC", "Java + Python + Spring Boot");
        assertThat(admin.findTextField()
                        .withLabel("New skill cluster name")
                        .getComponent()
                        .getValue()).isEmpty();
    }

    @Test
    void admin_who_adds_an_existing_cluster_is_told_it_exists() {
        admin.findTextField()
             .withLabel("New skill cluster name")
             .setValue("java + sql");
        admin.findButton()
             .withText("Add skill cluster")
             .click();

        assertThat(clusterNames()).hasSize(12);
        assertThat(admin.findTextField()
                        .withLabel("New skill cluster name")
                        .getComponent()
                        .getErrorMessage()).contains("already exists");
    }

    @Test
    void admin_who_adds_without_a_name_is_told_what_is_needed() {
        admin.findButton()
             .withText("Add skill cluster")
             .click();

        assertThat(clusterNames()).hasSize(12);
        assertThat(admin.findTextField()
                        .withLabel("New skill cluster name")
                        .getComponent()
                        .getErrorMessage()).isEqualTo("Skill cluster name is required.");
    }

    @Test
    void the_missing_name_error_stays_while_the_field_holds_only_spaces_and_clears_once_there_is_text() {
        admin.findButton()
             .withText("Add skill cluster")
             .click();
        var field = admin.findTextField()
                         .withLabel("New skill cluster name");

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
    void rename_dialog_field_keeps_its_fixed_width_and_may_shrink_on_a_phone() {
        clickOnRow("Java + SQL", "Rename");

        var field = admin.find(TextField.class)
                         .withLabel("Name")
                         .single();
        // The width must stay a plain length: a percentage here collapses the dialog to the field's default width
        assertThat(field.getWidth()).isEqualTo("24em");
        assertThat(field.getMaxWidth()).isEqualTo("100%");
    }

    @Test
    void row_actions_are_icon_buttons_that_carry_the_hover_class() {
        var actions = admin.find(Button.class, admin.findGrid(SkillClusterRow.class)
                                                    .getCellComponent(0, 1))
                           .all();

        assertThat(actions).hasSize(2)
                           .allSatisfy(button -> {
                               assertThat(button.getClassNames()).contains("hb-row-icon");
                               assertThat(button.getText()).isEmpty();
                               assertThat(button.getIcon()).isNotNull();
                           });
    }

    @Test
    void admin_renames_a_cluster_to_fix_a_typo() {
        admin.findTextField()
             .withLabel("New skill cluster name")
             .setValue("Go + gRPC");
        admin.findButton()
             .withText("Add skill cluster")
             .click();

        clickOnRow("Go + gRPC", "Rename");
        admin.findTextField()
             .withLabel("Name")
             .setValue("Go + gRPC + Docker");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(clusterNames()).hasSize(13)
                                  .containsSequence("C# + Angular", "Go + gRPC + Docker", "Java + Python + Spring Boot")
                                  .doesNotContain("Go + gRPC");
        assertThat(admin.findButton()
                        .withText("Save")
                        .exists()).as("rename dialog is closed")
                                  .isFalse();
    }

    @Test
    void admin_who_saves_a_rename_without_changing_the_name_gets_no_toast() {
        List<String> before = clusterNames();

        clickOnRow("Java + SQL", "Rename");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(clusterNames()).isEqualTo(before);
        assertThat(admin.findButton()
                        .withText("Save")
                        .exists()).as("rename dialog is closed")
                                  .isFalse();
        assertThat(admin.find(NotificationLocator::new)
                        .exists()).as("a toast")
                                  .isFalse();
    }

    @Test
    void admin_who_renames_a_cluster_gets_a_toast() {
        clickOnRow("Java + SQL", "Rename");
        admin.findTextField()
             .withLabel("Name")
             .setValue("Java + SQL + JPA");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(admin.find(NotificationLocator::new)
                        .exists()).as("a toast")
                                  .isTrue();
    }

    @Test
    void quick_add_field_reports_every_keystroke_so_an_error_clears_while_typing() {
        // browserless setValue() fires the listener whatever the mode, so the mode itself is what must be asserted
        assertThat(admin.find(TextField.class)
                        .single()
                        .getValueChangeMode()).isEqualTo(ValueChangeMode.EAGER);
    }

    @Test
    void quick_add_field_has_focus_when_the_page_loads() {
        assertThat(admin.find(TextField.class)
                        .single()
                        .isAutofocus()).isTrue();
    }

    @Test
    void rename_dialog_does_not_close_when_the_admin_clicks_outside_it() {
        clickOnRow("Java + SQL", "Rename");

        assertThat(admin.find(Dialog.class)
                        .single()
                        .isCloseOnOutsideClick()).isFalse();
    }

    @Test
    void admin_who_renames_to_another_clusters_name_is_told_it_exists() {
        clickOnRow("C# + Angular", "Rename");
        admin.findTextField()
             .withLabel("Name")
             .setValue("java + sql");
        admin.findButton()
             .withText("Save")
             .click();

        assertThat(admin.findTextField()
                        .withLabel("Name")
                        .getComponent()
                        .getErrorMessage()).contains("already exists");
        assertThat(clusterNames()).contains("C# + Angular");
    }

    @Test
    void admin_who_cancels_a_rename_changes_nothing() {
        List<String> before = clusterNames();

        clickOnRow("Java + SQL", "Rename");
        admin.findTextField()
             .withLabel("Name")
             .setValue("Something else");
        admin.findButton()
             .withText("Cancel")
             .click();

        assertThat(clusterNames()).isEqualTo(before);
    }

    @Test
    void admin_removes_a_cluster_after_confirming() {
        clickOnRow("Java + SQL", "Remove");

        ConfirmDialogLocator confirm = admin.find(ConfirmDialogLocator::new);
        assertThat(confirm.getHeader()).isEqualTo("Remove skill cluster?");
        assertThat(confirm.getText()).contains("\u201CJava + SQL\u201D")
                                     .contains("can\u2019t be undone");
        confirm.confirm();

        assertThat(clusterNames()).hasSize(11)
                                  .doesNotContain("Java + SQL");
    }

    @Test
    void admin_who_cancels_a_removal_keeps_the_cluster() {
        clickOnRow("Java + SQL", "Remove");
        admin.find(ConfirmDialogLocator::new)
             .cancel();

        assertThat(clusterNames()).hasSize(12)
                                  .contains("Java + SQL");
    }

    private void clickOnRow(String clusterName, String action) {
        int row = clusterNames().indexOf(clusterName);
        assertThat(row).as("row of " + clusterName)
                       .isGreaterThanOrEqualTo(0);
        // The row actions are icon-only, so they are found by the aria-label that names action and row
        admin.find(Button.class, admin.findGrid(SkillClusterRow.class)
                                      .getCellComponent(row, 1))
             .withAriaLabel(action + " " + clusterName)
             .single()
             .click();
    }

    private List<String> clusterNames() {
        GridLocator<SkillClusterRow> grid = admin.findGrid(SkillClusterRow.class);
        return IntStream.range(0, grid.size())
                        .mapToObj(grid::getRow)
                        .map(SkillClusterRow::name)
                        .toList();
    }
}
