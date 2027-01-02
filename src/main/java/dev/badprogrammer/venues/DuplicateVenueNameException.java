package dev.badprogrammer.venues;

/**
 * A venue with this name (ignoring case) already exists.
 */
public class DuplicateVenueNameException extends RuntimeException {

    public DuplicateVenueNameException(String name) {
        super("A venue named \"" + name + "\" already exists");
    }
}
