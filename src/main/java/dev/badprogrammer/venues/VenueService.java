package dev.badprogrammer.venues;

import java.util.List;

import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static dev.badprogrammer.jooq.tables.Venue.VENUE;

/**
 * Reads through jOOQ, writes through JPA.
 */
@Service
@Transactional
public class VenueService {

    private final VenueRepository repository;
    private final DSLContext      dsl;

    VenueService(VenueRepository repository, DSLContext dsl) {
        this.repository = repository;
        this.dsl        = dsl;
    }

    private static String requireName(String name) {
        String trimmed = name.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("A venue needs a name");
        }
        return trimmed;
    }

    /**
     * @throws IllegalArgumentException for a college or an office without a city and a state
     */
    private static void requireLocation(VenueKind kind, @Nullable String city, @Nullable String state) {
        if (kind.requiresLocation() && (city == null || state == null)) {
            throw new IllegalArgumentException(
                    "A " + kind.label().toLowerCase() + " needs a city and a state");
        }
    }

    /**
     * Trims, and turns blank into "not given".
     */
    private static @Nullable String optional(@Nullable String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.strip();
    }

    @Transactional(readOnly = true)
    public List<VenueRow> findAll() {
        return dsl.select(VENUE.ID, VENUE.NAME, VENUE.KIND, VENUE.CITY, VENUE.STATE)
                  .from(VENUE)
                  // A to Z ignoring case, like the unique index on LOWER(name); the id only breaks ties
                  .orderBy(DSL.lower(VENUE.NAME), VENUE.ID)
                  .fetch(r -> new VenueRow(r.get(VENUE.ID), r.get(VENUE.NAME), VenueKind.valueOf(r.get(VENUE.KIND)),
                                           r.get(VENUE.CITY), r.get(VENUE.STATE)));
    }

    /**
     * @throws DuplicateVenueNameException if the name is taken, ignoring case
     * @throws IllegalArgumentException    for a blank name, or a college or an office without a city and a state
     */
    public void add(String name, VenueKind kind, @Nullable String city, @Nullable String state) {
        String trimmed = requireName(name);
        requireLocation(kind, optional(city), optional(state));
        if (repository.existsByNameIgnoreCase(trimmed)) {
            throw new DuplicateVenueNameException(trimmed);
        }
        try {
            repository.saveAndFlush(new Venue(trimmed, kind, optional(city), optional(state)));
        } catch (DataIntegrityViolationException e) {
            // Lost a race with a concurrent add of the same name: the unique index is the backstop.
            throw new DuplicateVenueNameException(trimmed);
        }
    }

    /**
     * @throws DuplicateVenueNameException if another venue has the name, ignoring case
     */
    public void update(long id, String name, VenueKind kind, @Nullable String city, @Nullable String state) {
        String trimmed = requireName(name);
        requireLocation(kind, optional(city), optional(state));
        if (repository.existsByNameIgnoreCaseAndIdNot(trimmed, id)) {
            throw new DuplicateVenueNameException(trimmed);
        }
        Venue venue = repository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("No venue " + id));
        venue.update(trimmed, kind, optional(city), optional(state));
        repository.flush();
    }

    /**
     * Removing a venue that no longer exists is a no-op.
     */
    public void remove(long id) {
        repository.deleteById(id);
        repository.flush();
    }
}
