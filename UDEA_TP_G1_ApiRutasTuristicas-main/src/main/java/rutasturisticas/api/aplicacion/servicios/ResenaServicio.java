package rutasturisticas.api.aplicacion.servicios;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import rutasturisticas.api.dominio.entidades.Parada;
import rutasturisticas.api.dominio.entidades.Resena;
import rutasturisticas.api.infraestructura.almacenamiento.AlmacenamientoFotosResena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IResenaRepositorio;
import rutasturisticas.api.presentacion.dto.ResenaRespuesta;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResenaServicio {

    private static final int MAX_FOTOS = 5;
    private static final int MAX_COMENTARIO = 2000;

    private final IResenaRepositorio resenaRepositorio;
    private final IParadaRepositorio paradaRepositorio;
    private final AlmacenamientoFotosResena almacenamiento;

    public ResenaServicio(
            IResenaRepositorio resenaRepositorio,
            IParadaRepositorio paradaRepositorio,
            AlmacenamientoFotosResena almacenamiento) {
        this.resenaRepositorio = resenaRepositorio;
        this.paradaRepositorio = paradaRepositorio;
        this.almacenamiento = almacenamiento;
    }

    @Transactional(readOnly = true)
    public List<ResenaRespuesta> listar(int idParada) {
        verificarParada(idParada);
        return resenaRepositorio.findByParadaIdOrderByFechaCreacionDesc(idParada).stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public ResenaRespuesta agregar(
            int idParada,
            int calificacion,
            String comentario,
            List<MultipartFile> fotos) {
        Parada parada = verificarParada(idParada);
        validarResena(calificacion, comentario, fotos);

        List<String> nombresGuardados = new ArrayList<>();
        try {
            if (fotos != null) {
                for (MultipartFile foto : fotos) {
                    try {
                        nombresGuardados.add(almacenamiento.guardar(foto));
                    } catch (IllegalArgumentException error) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, error.getMessage(), error);
                    }
                }
            }

            Resena resena = new Resena();
            resena.setParada(parada);
            resena.setCalificacion(calificacion);
            resena.setComentario(comentario.trim());
            resena.setFechaCreacion(Instant.now());
            resena.setFotos(nombresGuardados);
            return convertir(resenaRepositorio.save(resena));
        } catch (IOException | RuntimeException error) {
            for (String nombre : nombresGuardados) {
                try {
                    almacenamiento.eliminar(nombre);
                } catch (IOException errorLimpieza) {
                    error.addSuppressed(errorLimpieza);
                }
            }
            if (error instanceof ResponseStatusException responseStatusException) {
                throw responseStatusException;
            }
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la reseña y sus fotos.",
                    error);
        }
    }

    @Transactional(readOnly = true)
    public byte[] obtenerFoto(int idResena, String nombreArchivo) {
        Resena resena = resenaRepositorio.findById(idResena)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada."));
        if (!resena.getFotos().contains(nombreArchivo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto no encontrada.");
        }
        try {
            return almacenamiento.leer(nombreArchivo);
        } catch (IOException | IllegalArgumentException error) {
            if (error instanceof IllegalArgumentException) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre de foto inválido.", error);
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto no encontrada.", error);
        }
    }

    private Parada verificarParada(int idParada) {
        return paradaRepositorio.findById(idParada)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sitio no encontrado."));
    }

    private void validarResena(int calificacion, String comentario, List<MultipartFile> fotos) {
        if (calificacion < 1 || calificacion > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La calificación debe estar entre 1 y 5.");
        }
        if (comentario == null || comentario.isBlank() || comentario.length() > MAX_COMENTARIO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El comentario es obligatorio y no puede superar 2000 caracteres.");
        }
        if (fotos != null && fotos.size() > MAX_FOTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se permiten máximo 5 fotos por reseña.");
        }
    }

    private ResenaRespuesta convertir(Resena resena) {
        List<String> urls = resena.getFotos().stream()
                .map(nombre -> "/api/resenas/" + resena.getId() + "/fotos/" + nombre)
                .toList();
        return new ResenaRespuesta(
                resena.getId(),
                resena.getParada().getId(),
                resena.getCalificacion(),
                resena.getComentario(),
                resena.getFechaCreacion(),
                urls);
    }
}
