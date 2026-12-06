package rutasturisticas.api.presentacion.controladores;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import rutasturisticas.api.aplicacion.servicios.ResenaServicio;
import rutasturisticas.api.infraestructura.almacenamiento.AlmacenamientoFotosResena;
import rutasturisticas.api.presentacion.dto.ResenaRespuesta;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ResenaControlador {

    private final ResenaServicio servicio;
    private final AlmacenamientoFotosResena almacenamiento;

    public ResenaControlador(ResenaServicio servicio, AlmacenamientoFotosResena almacenamiento) {
        this.servicio = servicio;
        this.almacenamiento = almacenamiento;
    }

    @GetMapping("/paradas/{idParada}/resenas")
    public List<ResenaRespuesta> listar(@PathVariable int idParada) {
        return servicio.listar(idParada);
    }

    @PostMapping(path = "/paradas/{idParada}/resenas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResenaRespuesta> agregar(
            @PathVariable int idParada,
            @RequestParam int calificacion,
            @RequestParam String comentario,
            @RequestPart(name = "fotos", required = false) List<MultipartFile> fotos) {
        ResenaRespuesta resena = servicio.agregar(idParada, calificacion, comentario, fotos);
        return ResponseEntity.status(HttpStatus.CREATED).body(resena);
    }

    @GetMapping("/resenas/{idResena}/fotos/{nombreArchivo}")
    public ResponseEntity<byte[]> obtenerFoto(
            @PathVariable int idResena,
            @PathVariable String nombreArchivo) {
        byte[] foto = servicio.obtenerFoto(idResena, nombreArchivo);
        String tipo = almacenamiento.tipoContenido(nombreArchivo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, tipo)
                .header("X-Content-Type-Options", "nosniff")
                .body(foto);
    }
}
