package quarkus.soccer.game.team.datatransferobject;

import org.junit.jupiter.api.Test;

import static quarkus.soccer.game.team.PojoAssertions.assertGettersWellImplemented;

class TeamDTOTest {

    @Test
    void boilerplate() {
        final Class<?> teamDTO = TeamDTO.class;

        assertGettersWellImplemented(teamDTO);
    }

}