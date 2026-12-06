package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColombiaCatalogoInicialTest {

    @Test
    void contieneAlMenosCuatroSitiosEnCadaRegionNatural() {
        Map<String, Long> conteos = ColombiaCatalogoInicial.sitiosIniciales().stream()
                .collect(Collectors.groupingBy(
                        ColombiaCatalogoInicial.SitioTuristico::region,
                        Collectors.counting()));

        assertEquals(24, ColombiaCatalogoInicial.sitiosIniciales().size());
        for (String region : Set.of("Andina", "Caribe", "Pacífica", "Orinoquía", "Amazonía", "Insular")) {
            assertTrue(conteos.getOrDefault(region, 0L) >= 4, "Faltan sitios en la región " + region);
        }
    }
}
