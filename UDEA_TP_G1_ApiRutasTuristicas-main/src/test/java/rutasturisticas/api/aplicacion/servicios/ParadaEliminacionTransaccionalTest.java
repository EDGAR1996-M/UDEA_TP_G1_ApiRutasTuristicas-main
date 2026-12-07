package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.dominio.entidades.Resena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IResenaRepositorio;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ParadaEliminacionTransaccionalTest {

    private final IParadaRepositorio paradaRepositorio = mock(IParadaRepositorio.class);
    private final IResenaRepositorio resenaRepositorio = mock(IResenaRepositorio.class);
    private final ParadaEliminacionTransaccional eliminacion =
            new ParadaEliminacionTransaccional(paradaRepositorio, resenaRepositorio);

    @Test
    void eliminaResenasAntesDeEliminarLaParadaYDevuelveSusFotos() {
        Parada parada = new Parada();
        Resena resena = new Resena();
        resena.setFotos(List.of("foto.jpg"));
        when(paradaRepositorio.findById(8)).thenReturn(Optional.of(parada));
        when(resenaRepositorio.findByParadaIdOrderByFechaCreacionDesc(8)).thenReturn(List.of(resena));

        assertEquals(List.of("foto.jpg"), eliminacion.eliminar(8).orElseThrow());

        var orden = inOrder(resenaRepositorio, paradaRepositorio);
        orden.verify(resenaRepositorio).deleteAll(List.of(resena));
        orden.verify(paradaRepositorio).delete(parada);
    }

    @Test
    void siLaParadaNoExisteNoIntentaEliminarResenas() {
        when(paradaRepositorio.findById(8)).thenReturn(Optional.empty());

        assertEquals(Optional.empty(), eliminacion.eliminar(8));

        verifyNoInteractions(resenaRepositorio);
    }
}
