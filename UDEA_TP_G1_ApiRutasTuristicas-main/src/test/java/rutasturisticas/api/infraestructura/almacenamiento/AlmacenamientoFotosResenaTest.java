package rutasturisticas.api.infraestructura.almacenamiento;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlmacenamientoFotosResenaTest {

    @TempDir
    Path directorio;

    @Test
    void guardaUnaImagenPngConNombreGenerado() throws Exception {
        AlmacenamientoFotosResena almacenamiento = new AlmacenamientoFotosResena(directorio.toString());
        byte[] firmaPng = new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        };
        MockMultipartFile imagen = new MockMultipartFile("fotos", "sitio.png", "image/png", firmaPng);

        String nombre = almacenamiento.guardar(imagen);

        assertTrue(nombre.matches("[0-9a-fA-F-]{36}\\.png"));
        assertTrue(Files.exists(directorio.resolve(nombre)));
        assertEquals("image/png", almacenamiento.tipoContenido(nombre));
    }

    @Test
    void rechazaArchivosQueNoSonImagenesPermitidas() {
        AlmacenamientoFotosResena almacenamiento = new AlmacenamientoFotosResena(directorio.toString());
        MockMultipartFile archivo = new MockMultipartFile("fotos", "payload.exe", "application/octet-stream",
                new byte[] { 1, 2, 3 });

        assertThrows(IllegalArgumentException.class, () -> almacenamiento.guardar(archivo));
    }
}
