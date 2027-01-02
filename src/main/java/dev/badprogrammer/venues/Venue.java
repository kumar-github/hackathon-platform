package dev.badprogrammer.venues;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.jspecify.annotations.Nullable;

/**
 * Write-side aggregate. Never handed to a view: reads go through {@link VenueRow}.
 */
@Entity
@Table(name = "venue")
class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private VenueKind kind;

    private @Nullable String city;

    private @Nullable String state;

    protected Venue() {
        // for JPA
        this.name = "";
        this.kind = VenueKind.COLLEGE;
    }

    Venue(String name, VenueKind kind, @Nullable String city, @Nullable String state) {
        this.name  = name;
        this.kind  = kind;
        this.city  = city;
        this.state = state;
    }

    void update(String name, VenueKind kind, @Nullable String city, @Nullable String state) {
        this.name  = name;
        this.kind  = kind;
        this.city  = city;
        this.state = state;
    }
}
