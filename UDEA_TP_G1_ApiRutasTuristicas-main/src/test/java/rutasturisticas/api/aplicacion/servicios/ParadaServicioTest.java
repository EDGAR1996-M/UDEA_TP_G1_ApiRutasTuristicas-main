package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.infraestructura.almacenamiento.AlmacenamientoFotosResena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ParadaServicioTest {

    private final IParadaRepositorio repositorio = mock(IParadaRepositorio.class);
    private final ParadaEliminacionTransaccional eliminacion = mock(ParadaEliminacionTransaccional.class);
    private final AlmacenamientoFotosResena almacenamiento = mock(AlmacenamientoFotosResena.class);
    private final ParadaServicio servicio = new ParadaServicio(repositorio, eliminacion, almacenamiento);

    @Test
    void noPermiteAgregarSitioSinFuenteHttps() {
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
        Parada parada = new Parada();
        parada.setFuenteVerificacion("https://fuente.example/sitio");

        servicio.agregar(parada);

        verify(repositorio).save(parada);
    }

    @Test
    void eliminaLasFotosAsociadasDespuesDeEliminarLaParada() throws IOException {
        when(eliminacion.eliminar(8)).thenReturn(Optional.of(List.of("foto.jpg")));

        assertTrue(servicio.eliminar(8));

        verify(almacenamiento).eliminar("foto.jpg");
    }

    @Test
    void devuelveFalseCuandoLaParadaNoExiste() {
        when(eliminacion.eliminar(8)).thenReturn(Optional.empty());

        assertFalse(servicio.eliminar(8));
    }

    @Test
    void informaSiFallaLaEliminacionDeUnaFoto() throws IOException {
        when(eliminacion.eliminar(8)).thenReturn(Optional.of(List.of("foto.jpg")));
        doThrow(new IOException("No se pudo borrar")).when(almacenamiento).eliminar("foto.jpg");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.eliminar(8));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, error.getStatusCode());
    }
}
