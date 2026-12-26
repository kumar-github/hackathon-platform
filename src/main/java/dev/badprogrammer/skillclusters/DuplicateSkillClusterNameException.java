package dev.badprogrammer.skillclusters;

/**
 * A cluster with this name (ignoring case) already exists.
 */
public class DuplicateSkillClusterNameException extends RuntimeException {

    public DuplicateSkillClusterNameException(String name) {
        super("A skill cluster named \"" + name + "\" already exists");
    }
}
