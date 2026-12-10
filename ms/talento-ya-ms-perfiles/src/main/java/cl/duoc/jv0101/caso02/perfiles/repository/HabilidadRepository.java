package cl.duoc.jv0101.caso02.perfiles.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.duoc.jv0101.caso02.perfiles.model.Habilidad;

public interface HabilidadRepository extends JpaRepository<Habilidad, Long> {

    List<Habilidad> findByPerfilId(Long perfilId);

    Optional<Habilidad> findByIdAndPerfilId(Long id, Long perfilId);
}
