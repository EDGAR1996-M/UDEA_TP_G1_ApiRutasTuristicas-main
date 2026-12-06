package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class ParadaServicioTest {

    @Test
    void noPermiteAgregarSitioSinFuenteHttps() {
        IParadaRepositorio repositorio = mock(IParadaRepositorio.class);
        ParadaServicio servicio = new ParadaServicio();
        ReflectionTestUtils.setField(servicio, "repositorio", repositorio);
        Parada parada = new Parada();
        parada.setFuenteVerificacion("http://ejemplo.com/sitio");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.agregar(parada));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repositorio, never()).save(any(Parada.class));
    }

    @Test
    void agregaSitioConFuenteHttps() {
        IParadaRepositorio repositorio = mock(IParadaRepositorio.class);
        ParadaServicio servicio = new ParadaServicio();
        ReflectionTestUtils.setField(servicio, "repositorio", repositorio);
        Parada parada = new Parada();
        parada.setFuenteVerificacion("https://fuente.example/sitio");

        servicio.agregar(parada);

        verify(repositorio).save(parada);
    }
}
