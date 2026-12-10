package cl.duoc.jv0101.caso02.perfiles.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.duoc.jv0101.caso02.perfiles.model.Habilidad;
import cl.duoc.jv0101.caso02.perfiles.model.Perfil;
import cl.duoc.jv0101.caso02.perfiles.repository.HabilidadRepository;
import cl.duoc.jv0101.caso02.perfiles.repository.PerfilRepository;

@Service
@Transactional
public class PerfilService {

    private final PerfilRepository repository;
    private final HabilidadRepository habilidadRepository;

    public PerfilService(PerfilRepository repository, HabilidadRepository habilidadRepository) {
        this.repository = repository;
        this.habilidadRepository = habilidadRepository;
    }

    @Transactional(readOnly = true)
    public List<Perfil> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Perfil> findById(Long id) {
        return repository.findById(id);
    }

    public Perfil create(Perfil recurso) {
        recurso.getHabilidades().forEach(h -> h.setPerfil(recurso));
        return repository.save(recurso);
    }

    public Optional<Perfil> update(Long id, Perfil datos) {
        return repository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setEmail(datos.getEmail());
            existente.setProfesion(datos.getProfesion());
            existente.setHabilidades(datos.getHabilidades());
            return repository.save(existente);
        });
    }

    public boolean delete(Long id) {
        return repository.findById(id).map(existente -> {
            repository.delete(existente);
            return true;
        }).orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<List<Habilidad>> findHabilidadesByPerfilId(Long perfilId) {
        return repository.findById(perfilId)
                .map(perfil -> habilidadRepository.findByPerfilId(perfil.getId()));
    }

    public Optional<Habilidad> addHabilidad(Long perfilId, Habilidad habilidad) {
        return repository.findById(perfilId).map(perfil -> {
            habilidad.setPerfil(perfil);
            return habilidadRepository.save(habilidad);
        });
    }

    public boolean deleteHabilidad(Long perfilId, Long habilidadId) {
        return habilidadRepository.findByIdAndPerfilId(habilidadId, perfilId).map(habilidad -> {
            habilidadRepository.delete(habilidad);
            return true;
        }).orElse(false);
    }
}
