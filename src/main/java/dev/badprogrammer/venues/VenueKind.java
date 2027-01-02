package dev.badprogrammer.venues;

/**
 * What a venue is. A college hackathon's venue is the college itself.
 */
public enum VenueKind {
    COLLEGE("College"),
    OFFICE("Office"),
    REMOTE("Remote");

    private final String label;

    VenueKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /**
     * A college or an office is a real place, so it needs a city and a state; a remote venue doesn't.
     */
    public boolean requiresLocation() {
        return this != REMOTE;
    }
}
