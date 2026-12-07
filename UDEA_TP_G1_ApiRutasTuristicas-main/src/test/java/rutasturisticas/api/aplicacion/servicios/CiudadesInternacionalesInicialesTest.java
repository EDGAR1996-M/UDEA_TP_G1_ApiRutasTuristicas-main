package rutasturisticas.api.aplicacion.servicios;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import rutasturisticas.api.dominio.entidades.Ciudad;
import rutasturisticas.api.dominio.entidades.Pais;
import rutasturisticas.api.infraestructura.repositorios.ICiudadRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IPaisRepositorio;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CiudadesInternacionalesInicialesTest {

    @Test
    void agregaAlMenosVeinteCiudadesYNoDuplicaAlEjecutarseDeNuevo() throws Exception {
        IPaisRepositorio paisRepositorio = mock(IPaisRepositorio.class);
        ICiudadRepositorio ciudadRepositorio = mock(ICiudadRepositorio.class);
        List<Pais> paises = new ArrayList<>();
        List<Ciudad> ciudades = new ArrayList<>();
        AtomicInteger siguienteIdPais = new AtomicInteger(1);
        AtomicInteger siguienteIdCiudad = new AtomicInteger(1);

        when(paisRepositorio.findAll()).thenAnswer(invocacion -> List.copyOf(paises));
        when(ciudadRepositorio.findAll()).thenAnswer(invocacion -> List.copyOf(ciudades));
        when(paisRepositorio.save(any(Pais.class))).thenAnswer(invocacion -> {
            Pais pais = invocacion.getArgument(0);
            if (pais.getId() == 0) {
                pais.setId(siguienteIdPais.getAndIncrement());
                paises.add(pais);
            }
            return pais;
        });
        when(ciudadRepositorio.save(any(Ciudad.class))).thenAnswer(invocacion -> {
            Ciudad ciudad = invocacion.getArgument(0);
            ciudad.setId(siguienteIdCiudad.getAndIncrement());
            ciudades.add(ciudad);
            return ciudad;
        });

        CiudadesInternacionalesIniciales catalogo =
                new CiudadesInternacionalesIniciales(paisRepositorio, ciudadRepositorio);
        DefaultApplicationArguments argumentos = new DefaultApplicationArguments(new String[0]);

        catalogo.run(argumentos);
        assertTrue(ciudades.size() >= 20);
        int cantidadInicial = ciudades.size();

        catalogo.run(argumentos);

        assertEquals(cantidadInicial, ciudades.size());
        assertEquals(CiudadesInternacionalesIniciales.ciudadesIniciales().size(), cantidadInicial);
    }
}
