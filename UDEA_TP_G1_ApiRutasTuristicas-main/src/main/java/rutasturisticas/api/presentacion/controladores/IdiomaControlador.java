package rutasturisticas.api.presentacion.controladores;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rutasturisticas.api.dominio.entidades.IdiomaSoportado;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/idiomas")
@CrossOrigin(origins = "*")
public class IdiomaControlador {

    @GetMapping({"", "/"})
    public List<Idioma> listar() {
        return Arrays.stream(IdiomaSoportado.values())
                .map(idioma -> new Idioma(idioma.getCodigo(), idioma.getNombre(), idioma.getContinentes()))
                .toList();
    }

    public record Idioma(String codigo, String nombre, List<String> continentes) {
    }
}
