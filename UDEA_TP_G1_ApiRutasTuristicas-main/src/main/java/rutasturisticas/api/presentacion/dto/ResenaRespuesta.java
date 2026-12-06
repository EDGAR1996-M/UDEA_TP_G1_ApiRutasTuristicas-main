package rutasturisticas.api.presentacion.dto;

import java.time.Instant;
import java.util.List;

public record ResenaRespuesta(
        int id,
        int idParada,
        int calificacion,
        String comentario,
        Instant fechaCreacion,
        List<String> fotos) {
}
