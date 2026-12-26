package dev.badprogrammer.skillclusters;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.jspecify.annotations.Nullable;

/**
 * Write-side aggregate. Never handed to a view: reads go through {@link SkillClusterRow}.
 */
@Entity
@Table(name = "skill_cluster")
class SkillCluster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    private String name;

    protected SkillCluster() {
        // for JPA
        this.name = "";
    }

    SkillCluster(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    void rename(String name) {
        this.name = name;
    }
}
