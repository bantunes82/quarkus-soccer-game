package quarkus.soccer.game.team.datatransferobject;

import org.junit.jupiter.api.Test;

import static quarkus.soccer.game.team.PojoAssertions.assertGettersWellImplemented;

class CountryDTOTest {

    @Test
    void boilerplate() {
        final Class<?> countryDTO = CountryDTO.class;

        assertGettersWellImplemented(countryDTO);
    }

}