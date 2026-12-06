package rutasturisticas.api.presentacion.controladores;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.util.ReflectionTestUtils;

import rutasturisticas.api.aplicacion.servicios.RutaServicio;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RutaControladorTest {

    @Test
    void listarAceptaLaRutaSinBarraFinal() throws Exception {
        RutaServicio servicio = mock(RutaServicio.class);
        when(servicio.listar()).thenReturn(List.of());
        RutaControlador controlador = new RutaControlador();
        ReflectionTestUtils.setField(controlador, "servicio", servicio);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controlador).build();

        mockMvc.perform(get("/api/rutas"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(servicio).listar();
    }

    @Test
    void listarPorRegionEntregaElFiltroAElServicio() throws Exception {
        RutaServicio servicio = mock(RutaServicio.class);
        when(servicio.listarRegion("Andina")).thenReturn(List.of());
        RutaControlador controlador = new RutaControlador();
        ReflectionTestUtils.setField(controlador, "servicio", servicio);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controlador).build();

        mockMvc.perform(get("/api/rutas").param("region", "Andina"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(servicio).listarRegion("Andina");
    }
}
