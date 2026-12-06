package rutasturisticas.api.infraestructura.almacenamiento;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
public class AlmacenamientoFotosResena {

    private static final long TAMANO_MAXIMO = 8L * 1024 * 1024;
    private final Path directorio;

    public AlmacenamientoFotosResena(
            @Value("${api.uploads.directory:uploads/resenas}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile archivo) throws IOException {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("La foto está vacía.");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("Cada foto debe pesar como máximo 8 MB.");
        }

        byte[] contenido = archivo.getBytes();
        if (contenido.length > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("Cada foto debe pesar como máximo 8 MB.");
        }
        String extension = detectarExtension(contenido);
        String nombre = UUID.randomUUID() + extension;
        Files.createDirectories(directorio);
        Files.write(directorio.resolve(nombre), contenido, StandardOpenOption.CREATE_NEW);
        return nombre;
    }

    public byte[] leer(String nombre) throws IOException {
        if (nombre == null || !nombre.matches("[0-9a-fA-F-]{36}\\.(jpg|png|gif|webp)")) {
            throw new IllegalArgumentException("Nombre de foto inválido.");
        }
        Path archivo = directorio.resolve(nombre).normalize();
        if (!archivo.getParent().equals(directorio) || !Files.isRegularFile(archivo)) {
            throw new IOException("No se encontró la foto solicitada.");
        }
        return Files.readAllBytes(archivo);
    }

    public String tipoContenido(String nombre) {
        if (nombre.endsWith(".jpg")) {
            return "image/jpeg";
        }
        if (nombre.endsWith(".png")) {
            return "image/png";
        }
        if (nombre.endsWith(".gif")) {
            return "image/gif";
        }
        return "image/webp";
    }

    public void eliminar(String nombre) throws IOException {
        Files.deleteIfExists(directorio.resolve(nombre).normalize());
    }

    private String detectarExtension(byte[] contenido) {
        if (contenido.length >= 3
                && (contenido[0] & 0xFF) == 0xFF
                && (contenido[1] & 0xFF) == 0xD8
                && (contenido[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (contenido.length >= 8
                && (contenido[0] & 0xFF) == 0x89
                && contenido[1] == 0x50
                && contenido[2] == 0x4E
                && contenido[3] == 0x47
                && contenido[4] == 0x0D
                && contenido[5] == 0x0A
                && contenido[6] == 0x1A
                && contenido[7] == 0x0A) {
            return ".png";
        }
        if (contenido.length >= 6
                && contenido[0] == 0x47
                && contenido[1] == 0x49
                && contenido[2] == 0x46
                && contenido[3] == 0x38
                && (contenido[4] == 0x37 || contenido[4] == 0x39)
                && contenido[5] == 0x61) {
            return ".gif";
        }
        if (contenido.length >= 12
                && contenido[0] == 0x52
                && contenido[1] == 0x49
                && contenido[2] == 0x46
                && contenido[3] == 0x46
                && contenido[8] == 0x57
                && contenido[9] == 0x45
                && contenido[10] == 0x42
                && contenido[11] == 0x50) {
            return ".webp";
        }
        throw new IllegalArgumentException("Formato no permitido. Usa JPEG, PNG, GIF o WebP.");
    }
}
