package cl.duoc.jv0101.caso02.perfiles.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.duoc.jv0101.caso02.perfiles.model.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    @Override
    @EntityGraph(attributePaths = "habilidades")
    List<Perfil> findAll();

    @Override
    @EntityGraph(attributePaths = "habilidades")
    Optional<Perfil> findById(Long id);
}
