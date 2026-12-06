package rutasturisticas.api.aplicacion.servicios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Ruta;
import rutasturisticas.api.infraestructura.repositorios.IRutaRepositorio;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Service
public class RutaServicio {

    @Autowired
    private IRutaRepositorio repositorio;

    public List<Ruta> listar() {
        return repositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }

    public List<Ruta> listarRegion(String region) {
        return repositorio.findByRegionIgnoreCaseOrderByNombreAsc(region.trim());
    }

    public List<Ruta> listarCiudad(int idCiudad) {
        return repositorio.findByCiudadId(idCiudad);
    }

    public Ruta get(int id) {
        return repositorio.findById(id).orElse(null);
    }

    public Ruta agregar(Ruta ruta) {
        validarTrazado(ruta);
        ruta.setId(0);
        return repositorio.save(ruta);
    }

    public Ruta modificar(Ruta ruta) {
        validarTrazado(ruta);
        if (!repositorio.existsById(ruta.getId())) {
            return null;
        }
        return repositorio.save(ruta);
    }

    public boolean eliminar(int id) {
        try {
            repositorio.deleteById(id);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private void validarTrazado(Ruta ruta) {
        if (ruta.getTrazado() == null || ruta.getTrazado().isEmpty()) {
            if (ruta.getFuenteTrazado() != null && !ruta.getFuenteTrazado().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La fuente del trazado requiere al menos dos puntos GPS.");
            }
            ruta.setTrazado(new ArrayList<>());
            return;
        }
        if (ruta.getTrazado().size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El trazado GPS debe contener al menos dos puntos.");
        }
        if (ruta.getFuenteTrazado() == null || ruta.getFuenteTrazado().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El trazado GPS debe incluir una fuente verificable HTTPS.");
        }
        URI fuente;
        try {
            fuente = URI.create(ruta.getFuenteTrazado());
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fuente del trazado debe ser una URL HTTPS válida.",
                    error);
        }
        if (!"https".equalsIgnoreCase(fuente.getScheme()) || fuente.getHost() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fuente del trazado debe ser una URL HTTPS válida.");
        }
        ruta.getTrazado().forEach(punto -> {
            if (punto == null
                    || punto.getLongitud() == null
                    || punto.getLatitud() == null
                    || punto.getLongitud().compareTo(java.math.BigDecimal.valueOf(-180)) < 0
                    || punto.getLongitud().compareTo(java.math.BigDecimal.valueOf(180)) > 0
                    || punto.getLatitud().compareTo(java.math.BigDecimal.valueOf(-90)) < 0
                    || punto.getLatitud().compareTo(java.math.BigDecimal.valueOf(90)) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El trazado contiene coordenadas GPS inválidas.");
            }
        });
    }
}
