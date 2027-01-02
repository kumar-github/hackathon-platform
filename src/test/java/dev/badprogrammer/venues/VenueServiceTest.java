package dev.badprogrammer.venues;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class VenueServiceTest {

    @Autowired
    VenueService service;

    @Test
    void there_are_no_venues_until_the_admin_adds_some() {
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void admin_adds_a_college_and_it_is_listed_with_its_location() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        assertThat(service.findAll()).singleElement()
                                     .satisfies(v -> {
                                         assertThat(v.name()).isEqualTo("JNTU Kakinada");
                                         assertThat(v.kind()).isEqualTo(VenueKind.COLLEGE);
                                         assertThat(v.location()).isEqualTo("Kakinada, Andhra Pradesh");
                                     });
    }

    @Test
    void venues_are_sorted_by_name_ignoring_case() {
        service.add("zeta campus", VenueKind.OFFICE, "Hyderabad", "Telangana");
        service.add("Beta College", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        assertThat(service.findAll()).extracting(VenueRow::name)
                                     .containsExactly("Beta College", "zeta campus");
    }

    @Test
    void name_city_and_state_are_trimmed_and_blank_city_or_state_means_not_given() {
        service.add("  Vijayawada \u2014 Remote ", VenueKind.REMOTE, "   ", " Andhra Pradesh ");

        assertThat(service.findAll()).singleElement()
                                     .satisfies(v -> {
                                         assertThat(v.name()).isEqualTo("Vijayawada \u2014 Remote");
                                         assertThat(v.city()).isNull();
                                         assertThat(v.state()).isEqualTo("Andhra Pradesh");
                                         assertThat(v.location()).isEqualTo("Andhra Pradesh");
                                     });
    }

    @Test
    void a_venue_with_no_city_or_state_has_an_empty_location() {
        service.add("Vijayawada \u2014 Remote", VenueKind.REMOTE, null, null);

        assertThat(service.findAll()).singleElement()
                                     .extracting(VenueRow::location)
                                     .isEqualTo("");
    }

    @Test
    void a_college_or_an_office_needs_a_city_and_a_state() {
        assertThatThrownBy(() -> service.add("JNTU Kakinada", VenueKind.COLLEGE, null, "Andhra Pradesh")).isInstanceOf(
                IllegalArgumentException.class)
                                                                                                        .hasMessage(
                                                                                                                "A college needs a city and a state");
        assertThatThrownBy(() -> service.add("Head Office", VenueKind.OFFICE, "Hyderabad", "  ")).isInstanceOf(
                IllegalArgumentException.class);
        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void a_remote_venue_needs_no_city_or_state() {
        service.add("Vijayawada \u2014 Remote", VenueKind.REMOTE, null, null);

        assertThat(service.findAll()).extracting(VenueRow::name)
                                     .containsExactly("Vijayawada \u2014 Remote");
    }

    @Test
    void editing_a_venue_cannot_take_away_the_city_of_a_college() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");
        long id = idOf("JNTU Kakinada");

        assertThatThrownBy(() -> service.update(id, "JNTU Kakinada", VenueKind.COLLEGE, "", "Andhra Pradesh")).isInstanceOf(
                IllegalArgumentException.class);
        assertThat(service.findAll()).singleElement()
                                     .extracting(VenueRow::city)
                                     .isEqualTo("Kakinada");
    }

    @Test
    void a_name_that_differs_only_by_case_is_a_duplicate() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        assertThatThrownBy(() -> service.add("jntu kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh")).isInstanceOf(
                DuplicateVenueNameException.class);
    }

    @Test
    void a_blank_name_is_rejected() {
        assertThatThrownBy(() -> service.add("   ", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh")).isInstanceOf(
                IllegalArgumentException.class);
    }

    @Test
    void admin_edits_every_field_of_a_venue() {
        service.add("JNTU Kakinda", VenueKind.OFFICE, "Hyderabad", "Telangana");

        service.update(idOf("JNTU Kakinda"), "JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        assertThat(service.findAll()).singleElement()
                                     .satisfies(v -> {
                                         assertThat(v.name()).isEqualTo("JNTU Kakinada");
                                         assertThat(v.kind()).isEqualTo(VenueKind.COLLEGE);
                                         assertThat(v.location()).isEqualTo("Kakinada, Andhra Pradesh");
                                     });
    }

    @Test
    void a_venue_can_be_saved_under_its_own_name_with_different_case() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        service.update(idOf("JNTU Kakinada"), "JNTU KAKINADA", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");

        assertThat(service.findAll()).extracting(VenueRow::name)
                                     .containsExactly("JNTU KAKINADA");
    }

    @Test
    void editing_a_venue_to_another_venues_name_is_a_duplicate() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");
        service.add("Head Office", VenueKind.OFFICE, "Hyderabad", "Telangana");
        long id = idOf("Head Office");

        assertThatThrownBy(() -> service.update(id, "jntu kakinada", VenueKind.OFFICE, "Hyderabad", "Telangana")).isInstanceOf(
                DuplicateVenueNameException.class);
    }

    @Test
    void admin_removes_a_venue() {
        service.add("JNTU Kakinada", VenueKind.COLLEGE, "Kakinada", "Andhra Pradesh");
        service.add("Head Office", VenueKind.OFFICE, "Hyderabad", "Telangana");

        service.remove(idOf("JNTU Kakinada"));

        assertThat(service.findAll()).extracting(VenueRow::name)
                                     .containsExactly("Head Office");
    }

    private long idOf(String name) {
        return service.findAll()
                      .stream()
                      .filter(r -> r.name()
                                    .equals(name))
                      .findFirst()
                      .orElseThrow()
                      .id();
    }
}
