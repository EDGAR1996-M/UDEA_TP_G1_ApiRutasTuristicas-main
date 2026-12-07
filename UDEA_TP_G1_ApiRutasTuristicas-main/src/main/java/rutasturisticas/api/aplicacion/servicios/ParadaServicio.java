package rutasturisticas.api.aplicacion.servicios;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.infraestructura.almacenamiento.AlmacenamientoFotosResena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
public class ParadaServicio {

    private final IParadaRepositorio repositorio;
    private final ParadaEliminacionTransaccional eliminacion;
    private final AlmacenamientoFotosResena almacenamiento;

    public ParadaServicio(
            IParadaRepositorio repositorio,
            ParadaEliminacionTransaccional eliminacion,
            AlmacenamientoFotosResena almacenamiento) {
        this.repositorio = repositorio;
        this.eliminacion = eliminacion;
        this.almacenamiento = almacenamiento;
    }

    public List<Parada> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public List<Parada> listarRuta(int idRuta) {
        return repositorio.findByRutaIdOrderByOrdenAsc(idRuta);
    }

    public Parada get(int id) {
        return repositorio.findById(id).orElse(null);
    }

    public Parada agregar(Parada parada) {
        validarFuente(parada);
        parada.setId(0);
        return repositorio.save(parada);
    }

    public Parada modificar(Parada parada) {
        validarFuente(parada);
        if (!repositorio.existsById(parada.getId())) {
            return null;
        }
        return repositorio.save(parada);
    }

    public boolean eliminar(int id) {
        Optional<List<String>> fotosEliminadas = eliminacion.eliminar(id);
        if (fotosEliminadas.isEmpty()) {
            return false;
        }
        IOException errorLimpieza = null;
        for (String foto : fotosEliminadas.get()) {
            try {
                almacenamiento.eliminar(foto);
            } catch (IOException error) {
                if (errorLimpieza == null) {
                    errorLimpieza = error;
                } else {
                    errorLimpieza.addSuppressed(error);
                }
            }
        }
        if (errorLimpieza != null) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "La parada y sus reseñas se eliminaron, pero no se pudieron borrar todas las fotos.",
                    errorLimpieza);
        }
        return true;
    }

    private void validarFuente(Parada parada) {
        String valor = parada.getFuenteVerificacion();
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El sitio debe incluir una fuente HTTPS para verificar su información.");
        }
        URI fuente;
        try {
            fuente = URI.create(valor);
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fuente del sitio debe ser una URL HTTPS válida.",
                    error);
        }
        if (!"https".equalsIgnoreCase(fuente.getScheme()) || fuente.getHost() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fuente del sitio debe ser una URL HTTPS válida.");
        }
    }
}