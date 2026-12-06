package rutasturisticas.api.presentacion.controladores;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import rutasturisticas.api.aplicacion.servicios.ParadaServicio;
import rutasturisticas.api.dominio.entidades.Parada;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ParadaControladorTest {

    @Test
    void crearSitioAceptaLaRutaSinBarraFinal() throws Exception {
        ParadaServicio servicio = mock(ParadaServicio.class);
        Parada parada = new Parada();
        parada.setId(8);
        when(servicio.agregar(any(Parada.class))).thenReturn(parada);
        ParadaControlador controlador = new ParadaControlador();
        ReflectionTestUtils.setField(controlador, "servicio", servicio);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controlador).build();

        mockMvc.perform(post("/api/paradas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":0,\"orden\":1}"))
                .andExpect(status().isOk());

        verify(servicio).agregar(any(Parada.class));
    }
}
