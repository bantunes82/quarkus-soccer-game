package quarkus.soccer.game.team.datatransferobject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static quarkus.soccer.game.team.PojoAssertions.assertGettersWellImplemented;

class ErrorDTOTest {

    @Test
    void boilerplate() {
        final Class<?> errorDTO = ErrorDTO.class;

        assertGettersWellImplemented(errorDTO);
    }

    @Test
    void testErrorDTONullValueInTheConstructor() {
        Assertions.assertThrows(NullPointerException.class, () -> new ErrorDTO(null), "errors is marked non-null but is null");
    }

}