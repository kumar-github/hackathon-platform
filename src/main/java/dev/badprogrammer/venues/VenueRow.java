package dev.badprogrammer.venues;

import org.jspecify.annotations.Nullable;

/**
 * What the Venues grid shows: one row per venue.
 */
public record VenueRow(long id, String name, VenueKind kind, @Nullable String city, @Nullable String state) {

    /**
     * "City, State", whichever of the two is known, or empty.
     */
    public String location() {
        if (city != null && state != null) {
            return city + ", " + state;
        }
        return city != null ? city : state != null ? state : "";
    }
}
