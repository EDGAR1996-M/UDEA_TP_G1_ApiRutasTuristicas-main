package rutasturisticas.api.aplicacion.servicios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;

import java.net.URI;
import java.util.List;

@Service
public class ParadaServicio {

    @Autowired
    private IParadaRepositorio repositorio;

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
        try {
            repositorio.deleteById(id);
            return true;
        } catch (Exception ex) {
            return false;
        }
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