package rutasturisticas.api.aplicacion.servicios;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rutasturisticas.api.dominio.entidades.Resena;
import rutasturisticas.api.infraestructura.repositorios.IParadaRepositorio;
import rutasturisticas.api.infraestructura.repositorios.IResenaRepositorio;

import java.util.List;
import java.util.Optional;

@Service
public class ParadaEliminacionTransaccional {

    private final IParadaRepositorio paradaRepositorio;
    private final IResenaRepositorio resenaRepositorio;

    public ParadaEliminacionTransaccional(
            IParadaRepositorio paradaRepositorio,
            IResenaRepositorio resenaRepositorio) {
        this.paradaRepositorio = paradaRepositorio;
        this.resenaRepositorio = resenaRepositorio;
    }

    @Transactional
    public Optional<List<String>> eliminar(int idParada) {
        return paradaRepositorio.findById(idParada).map(parada -> {
            List<Resena> resenas = resenaRepositorio.findByParadaIdOrderByFechaCreacionDesc(idParada);
            List<String> nombresFotos = resenas.stream()
                    .flatMap(resena -> resena.getFotos().stream())
                    .toList();
            resenaRepositorio.deleteAll(resenas);
            paradaRepositorio.delete(parada);
            return nombresFotos;
        });
    }
}
