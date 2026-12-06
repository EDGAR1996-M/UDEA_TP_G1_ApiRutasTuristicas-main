package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.PuntoGeografico;
import rutasturisticas.api.dominio.entidades.Ruta;
import rutasturisticas.api.infraestructura.repositorios.IRutaRepositorio;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class RutaServicioTest {

    @Test
    void exigeFuenteHttpsParaGuardarTrazadoGps() {
        IRutaRepositorio repositorio = mock(IRutaRepositorio.class);
        RutaServicio servicio = new RutaServicio();
        ReflectionTestUtils.setField(servicio, "repositorio", repositorio);
        Ruta ruta = new Ruta();
        ruta.setTrazado(List.of(punto("-74.1", "4.6"), punto("-74.2", "4.7")));
        ruta.setFuenteTrazado("http://ejemplo.com/ruta");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.agregar(ruta));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repositorio, never()).save(any(Ruta.class));
    }

    @Test
    void aceptaTrazadoConCoordenadasValidasYFuenteHttps() {
        IRutaRepositorio repositorio = mock(IRutaRepositorio.class);
        RutaServicio servicio = new RutaServicio();
        ReflectionTestUtils.setField(servicio, "repositorio", repositorio);
        Ruta ruta = new Ruta();
        ruta.setTrazado(List.of(punto("-74.1", "4.6"), punto("-74.2", "4.7")));
        ruta.setFuenteTrazado("https://fuente.example/ruta");

        servicio.agregar(ruta);

        verify(repositorio).save(ruta);
    }

    private PuntoGeografico punto(String longitud, String latitud) {
        PuntoGeografico punto = new PuntoGeografico();
        punto.setLongitud(new BigDecimal(longitud));
        punto.setLatitud(new BigDecimal(latitud));
        return punto;
    }
}
