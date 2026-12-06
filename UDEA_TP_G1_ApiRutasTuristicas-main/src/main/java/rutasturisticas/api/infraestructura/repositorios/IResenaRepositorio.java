package rutasturisticas.api.infraestructura.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rutasturisticas.api.dominio.entidades.Resena;

import java.util.List;

@Repository
public interface IResenaRepositorio extends JpaRepository<Resena, Integer> {

    List<Resena> findByParadaIdOrderByFechaCreacionDesc(int idParada);
}
