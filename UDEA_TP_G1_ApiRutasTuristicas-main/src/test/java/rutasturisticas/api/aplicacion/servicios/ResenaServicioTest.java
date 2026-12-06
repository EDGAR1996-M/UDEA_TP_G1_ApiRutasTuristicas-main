package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.dominio.entidades.Resena;
import rutasturisticas.api.infraestructura.almacenamiento.AlmacenamientoFotosResena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IResenaRepositorio;
import rutasturisticas.api.presentacion.dto.ResenaRespuesta;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResenaServicioTest {

    private final IResenaRepositorio resenaRepositorio = mock(IResenaRepositorio.class);
    private final IParadaRepositorio paradaRepositorio = mock(IParadaRepositorio.class);
    private final AlmacenamientoFotosResena almacenamiento = mock(AlmacenamientoFotosResena.class);
    private final ResenaServicio servicio = new ResenaServicio(resenaRepositorio, paradaRepositorio, almacenamiento);

    @Test
    void creaResenaAnonimaConPuntuacionYComentario() {
        Parada parada = new Parada();
        parada.setId(12);
        when(paradaRepositorio.findById(12)).thenReturn(Optional.of(parada));
        when(resenaRepositorio.save(any(Resena.class))).thenAnswer(invocacion -> {
            Resena resena = invocacion.getArgument(0);
            resena.setId(25);
            return resena;
        });

        ResenaRespuesta respuesta = servicio.agregar(12, 5, "  Muy bonito  ", null);

        assertEquals(25, respuesta.id());
        assertEquals(12, respuesta.idParada());
        assertEquals(5, respuesta.calificacion());
        assertEquals("Muy bonito", respuesta.comentario());
        verify(resenaRepositorio).save(any(Resena.class));
    }

    @Test
    void rechazaCalificacionFueraDelRangoSinGuardar() {
        Parada parada = new Parada();
        when(paradaRepositorio.findById(12)).thenReturn(Optional.of(parada));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.agregar(12, 6, "Comentario", null));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(resenaRepositorio, never()).save(any(Resena.class));
    }
}
