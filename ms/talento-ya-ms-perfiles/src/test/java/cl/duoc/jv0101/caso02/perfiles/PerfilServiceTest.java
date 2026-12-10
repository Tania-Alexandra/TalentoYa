package cl.duoc.jv0101.caso02.perfiles;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import cl.duoc.jv0101.caso02.perfiles.model.Habilidad;
import cl.duoc.jv0101.caso02.perfiles.model.Perfil;
import cl.duoc.jv0101.caso02.perfiles.repository.HabilidadRepository;
import cl.duoc.jv0101.caso02.perfiles.repository.PerfilRepository;
import cl.duoc.jv0101.caso02.perfiles.service.PerfilService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private PerfilRepository repository;

    @Mock
    private HabilidadRepository habilidadRepository;

    @InjectMocks
    private PerfilService service;

    private Habilidad habilidad(Long id, String nombre, String nivel) {
        Habilidad h = new Habilidad();
        h.setId(id);
        h.setNombre(nombre);
        h.setNivel(nivel);
        return h;
    }

    private Perfil recurso() {
        Perfil r = new Perfil();
        r.setId(1L);
        r.setNombre("Demo");
        r.setEmail("valor");
        r.setProfesion("valor");
        r.setHabilidades(List.of(habilidad(10L, "Java", "Avanzado")));
        return r;
    }

    @Test
    void listarRetornaTodos() {
        when(repository.findAll()).thenReturn(List.of(recurso()));
        assertThat(service.findAll()).hasSize(1);
    }

    @Test
    void buscarPorIdExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(recurso()));
        assertThat(service.findById(1L)).isPresent();
    }

    @Test
    void buscarPorIdInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.findById(9L)).isEmpty();
    }

    @Test
    void crearGuarda() {
        when(repository.save(any())).thenReturn(recurso());
        Perfil creado = service.create(recurso());
        assertThat(creado.getNombre()).isEqualTo("Demo");
        assertThat(creado.getHabilidades()).hasSize(1);
        assertThat(creado.getHabilidades().get(0).getPerfil()).isEqualTo(creado);
    }

    @Test
    void actualizarExistente() {
        Perfil datos = recurso();
        datos.setNombre("Actualizado");
        datos.setHabilidades(null);
        when(repository.findById(1L)).thenReturn(Optional.of(recurso()));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Optional<Perfil> resultado = service.update(1L, datos);
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombre()).isEqualTo("Actualizado");
        assertThat(resultado.get().getHabilidades()).isEmpty();
    }

    @Test
    void actualizarInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.update(9L, recurso())).isEmpty();
    }

    @Test
    void eliminarExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(recurso()));
        assertThat(service.delete(1L)).isTrue();
        verify(repository).delete(any());
    }

    @Test
    void eliminarInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.delete(9L)).isFalse();
    }

    @Test
    void listarHabilidadesDePerfilExistente() {
        when(repository.findById(1L)).thenReturn(Optional.of(recurso()));
        when(habilidadRepository.findByPerfilId(1L))
                .thenReturn(List.of(habilidad(10L, "Spring Boot", "Avanzado")));

        Optional<List<Habilidad>> resultado = service.findHabilidadesByPerfilId(1L);
        assertThat(resultado).isPresent();
        assertThat(resultado.get()).hasSize(1);
        assertThat(resultado.get().get(0).getNivel()).isEqualTo("Avanzado");
    }

    @Test
    void listarHabilidadesDePerfilInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.findHabilidadesByPerfilId(9L)).isEmpty();
    }

    @Test
    void agregarHabilidadAPerfilExistente() {
        Perfil perfil = recurso();
        Habilidad nueva = habilidad(null, "Docker", "Intermedio");
        when(repository.findById(1L)).thenReturn(Optional.of(perfil));
        when(habilidadRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Optional<Habilidad> resultado = service.addHabilidad(1L, nueva);
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getPerfil()).isEqualTo(perfil);
        assertThat(resultado.get().getNombre()).isEqualTo("Docker");
    }

    @Test
    void agregarHabilidadAPerfilInexistente() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThat(service.addHabilidad(9L, habilidad(null, "Docker", "Intermedio"))).isEmpty();
    }

    @Test
    void eliminarHabilidadExistente() {
        Habilidad hab = habilidad(10L, "Java", "Avanzado");
        when(habilidadRepository.findByIdAndPerfilId(10L, 1L)).thenReturn(Optional.of(hab));
        assertThat(service.deleteHabilidad(1L, 10L)).isTrue();
        verify(habilidadRepository).delete(hab);
    }

    @Test
    void eliminarHabilidadInexistente() {
        when(habilidadRepository.findByIdAndPerfilId(99L, 1L)).thenReturn(Optional.empty());
        assertThat(service.deleteHabilidad(1L, 99L)).isFalse();
    }
}
