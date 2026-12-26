package dev.badprogrammer.skillclusters;

import org.springframework.data.jpa.repository.JpaRepository;

interface SkillClusterRepository extends JpaRepository<SkillCluster, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
