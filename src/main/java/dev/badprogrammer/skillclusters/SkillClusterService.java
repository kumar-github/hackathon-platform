package dev.badprogrammer.skillclusters;

import java.util.List;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.badprogrammer.jooq.tables.SkillCluster.SKILL_CLUSTER;

/**
 * Reads through jOOQ, writes through JPA.
 */
@Service
@Transactional
public class SkillClusterService {

    private final SkillClusterRepository repository;
    private final DSLContext             dsl;

    SkillClusterService(SkillClusterRepository repository, DSLContext dsl) {
        this.repository = repository;
        this.dsl        = dsl;
    }

    private static String requireName(String name) {
        String trimmed = name.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("A skill cluster needs a name");
        }
        return trimmed;
    }

    @Transactional(readOnly = true)
    public List<SkillClusterRow> findAll() {
        return dsl.select(SKILL_CLUSTER.ID, SKILL_CLUSTER.NAME)
                  .from(SKILL_CLUSTER)
                  // A to Z ignoring case, like the unique index on LOWER(name); the id only breaks ties
                  .orderBy(DSL.lower(SKILL_CLUSTER.NAME), SKILL_CLUSTER.ID)
                  .fetch(r -> new SkillClusterRow(r.get(SKILL_CLUSTER.ID), r.get(SKILL_CLUSTER.NAME)));
    }

    /**
     * @throws DuplicateSkillClusterNameException if the name is taken, ignoring case
     */
    public void add(String name) {
        String trimmed = requireName(name);
        if (repository.existsByNameIgnoreCase(trimmed)) {
            throw new DuplicateSkillClusterNameException(trimmed);
        }
        save(new SkillCluster(trimmed), trimmed);
    }

    /**
     * @throws DuplicateSkillClusterNameException if another cluster has the name, ignoring case
     */
    public void rename(long id, String name) {
        String trimmed = requireName(name);
        if (repository.existsByNameIgnoreCaseAndIdNot(trimmed, id)) {
            throw new DuplicateSkillClusterNameException(trimmed);
        }
        SkillCluster cluster = repository.findById(id)
                                         .orElseThrow(() -> new IllegalArgumentException("No skill cluster " + id));
        cluster.rename(trimmed);
        repository.flush();
    }

    /**
     * Removing a cluster that no longer exists is a no-op.
     */
    public void remove(long id) {
        repository.deleteById(id);
        repository.flush();
    }

    private void save(SkillCluster cluster, String name) {
        try {
            repository.saveAndFlush(cluster);
        } catch (DataIntegrityViolationException e) {
            // Lost a race with a concurrent add of the same name: the unique index is the backstop.
            throw new DuplicateSkillClusterNameException(name);
        }
    }
}
