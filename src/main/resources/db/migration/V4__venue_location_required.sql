-- A college or an office is a real place, so it needs a city and a state; only a remote venue may leave them out.
ALTER TABLE venue
    ADD CONSTRAINT venue_location_required
        CHECK (kind = 'REMOTE' OR (city IS NOT NULL AND state IS NOT NULL));
