package rutasturisticas.api.dominio.entidades;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdiomaSoportadoTest {

    @Test
    void incluyeOchoIdiomasYRepresentaLosSieteContinentes() {
        Set<String> continentes = Arrays.stream(IdiomaSoportado.values())
                .flatMap(idioma -> idioma.getContinentes().stream())
                .collect(Collectors.toSet());

        assertEquals(8, IdiomaSoportado.values().length);
        assertTrue(continentes.containsAll(Set.of(
                "América del Norte", "América del Sur", "Europa", "África",
                "Asia", "Oceanía", "Antártida")));
    }
}
