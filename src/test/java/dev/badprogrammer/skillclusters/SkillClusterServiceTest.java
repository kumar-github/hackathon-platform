package dev.badprogrammer.skillclusters;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class SkillClusterServiceTest {

    @Autowired
    SkillClusterService service;

    @Test
    void org_taxonomy_of_twelve_clusters_is_there_from_the_start_sorted_by_name() {
        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .containsExactly("C# + Angular", "Java + Python + Spring Boot",
                                                      "Java + Spring Boot + REST",
                                                      "Java + Spring Boot + REST + Angular",
                                                      "Java + Spring Boot + REST + Cloud",
                                                      "Java + Spring Boot + REST + Cloud + DevOps",
                                                      "Java + Spring Boot + REST + DevOps",
                                                      "Java + Spring Boot + REST + Messaging",
                                                      "Java + Spring Boot + REST + Microservice",
                                                      "Java + Spring Boot + REST + React", "Java + SQL",
                                                      "React + Node.js");
    }

    @Test
    void clusters_are_sorted_by_name_ignoring_case() {
        service.add("zeta");
        service.add("Beta");

        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .startsWith("Beta", "C# + Angular")
                                     .endsWith("React + Node.js", "zeta");
    }

    @Test
    void admin_adds_a_cluster_and_it_shows_up_in_name_order_with_the_name_trimmed() {
        service.add("  Go + gRPC ");

        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .hasSize(13)
                                     .containsSequence("C# + Angular", "Go + gRPC", "Java + Python + Spring Boot");
    }

    @Test
    void a_name_that_differs_only_by_case_is_a_duplicate() {
        assertThatThrownBy(() -> service.add("java + sql")).isInstanceOf(DuplicateSkillClusterNameException.class);
    }

    @Test
    void a_blank_name_is_rejected() {
        assertThatThrownBy(() -> service.add("   ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void admin_renames_a_cluster_to_fix_a_typo() {
        service.add("Java + Sprng Boot");
        long id = idOf("Java + Sprng Boot");

        service.rename(id, "Java + Spring Boot");

        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .contains("Java + Spring Boot")
                                     .doesNotContain("Java + Sprng Boot");
    }

    @Test
    void a_cluster_can_be_saved_under_its_own_name_with_different_case() {
        long id = idOf("Java + SQL");

        service.rename(id, "JAVA + SQL");

        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .contains("JAVA + SQL");
    }

    @Test
    void renaming_to_another_clusters_name_is_a_duplicate() {
        long id = idOf("Java + SQL");

        assertThatThrownBy(() -> service.rename(id, "c# + angular")).isInstanceOf(
                DuplicateSkillClusterNameException.class);
    }

    @Test
    void admin_removes_a_cluster() {
        service.remove(idOf("Java + SQL"));

        assertThat(service.findAll()).extracting(SkillClusterRow::name)
                                     .hasSize(11)
                                     .doesNotContain("Java + SQL");
    }

    private long idOf(String name) {
        return service.findAll()
                      .stream()
                      .filter(r -> r.name()
                                    .equals(name))
                      .findFirst()
                      .orElseThrow()
                      .id();
    }
}
