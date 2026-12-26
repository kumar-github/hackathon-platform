package dev.badprogrammer.skillclusters.ui;

import com.vaadin.browserless.BrowserlessApplicationContext;
import java.util.List;
import java.util.stream.IntStream;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.grid.GridLocator;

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
                                  .endsWith("Go + gRPC");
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
                        .getErrorMessage()).contains("Enter a name");
    }

    private List<String> clusterNames() {
        GridLocator<SkillClusterRow> grid = admin.findGrid(SkillClusterRow.class);
        return IntStream.range(0, grid.size())
                        .mapToObj(grid::getRow)
                        .map(SkillClusterRow::name)
                        .toList();
    }
}
