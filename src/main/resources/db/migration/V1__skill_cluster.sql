-- Skill Cluster: the org's single shared taxonomy (global reference data, no hackathon_id).
CREATE TABLE skill_cluster
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL CHECK (btrim(name) <> '')
);

-- Names are unique ignoring case, so "java + sql" cannot be added next to "Java + SQL".
CREATE UNIQUE INDEX skill_cluster_name_key ON skill_cluster (lower(NAME));
