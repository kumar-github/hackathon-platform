-- Venue: reusable master data (global reference data, no hackathon_id). A college hackathon's venue is the college
-- itself; a fully remote squad gets a REMOTE venue row rather than a null venue.
CREATE TABLE venue
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL CHECK (BTRIM(name) <> ''),
    kind TEXT NOT NULL CHECK (kind IN ('COLLEGE', 'OFFICE', 'REMOTE')),
    city TEXT CHECK (city IS NULL OR BTRIM(city) <> ''),
    state TEXT CHECK (state IS NULL OR BTRIM(state) <> '')
);

-- Names are unique ignoring case, so "jntu kakinada" cannot be added next to "JNTU Kakinada".
CREATE UNIQUE INDEX venue_name_key ON venue (LOWER(name));
