package cl.duoc.jv0101.caso02.perfiles;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import cl.duoc.jv0101.caso02.perfiles.model.Habilidad;
import cl.duoc.jv0101.caso02.perfiles.model.Perfil;
import cl.duoc.jv0101.caso02.perfiles.service.PerfilService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PerfilControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PerfilService service;

    private Habilidad habilidad(Long id) {
        Habilidad h = new Habilidad();
        h.setId(id);
        h.setNombre("Java");
        h.setNivel("Avanzado");
        return h;
    }

    private Perfil recurso(Long id) {
        Perfil r = new Perfil();
        r.setId(id);
        r.setNombre("Demo");
        r.setEmail("valor");
        r.setProfesion("valor");
        r.agregarHabilidad(habilidad(id));
        return r;
    }

    private String body() throws Exception {
        return objectMapper.writeValueAsString(recurso(null));
    }

    @Test
    void listarDevuelve200YLista() throws Exception {
        when(service.findAll()).thenReturn(List.of(recurso(1L)));
        mockMvc.perform(get("/api/perfiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void obtenerExistenteDevuelve200() throws Exception {
        when(service.findById(1L)).thenReturn(Optional.of(recurso(1L)));
        mockMvc.perform(get("/api/perfiles/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Demo"))
            .andExpect(jsonPath("$.habilidades[0].nombre").value("Java"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.findById(1L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/perfiles/1")).andExpect(status().isNotFound());
    }

    @Test
    void crearValidoDevuelve201() throws Exception {
        when(service.create(any())).thenReturn(recurso(1L));
        mockMvc.perform(post("/api/perfiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void crearInvalidoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/perfiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarExistenteDevuelve200() throws Exception {
        Perfil actualizado = recurso(1L);
        actualizado.setNombre("Actualizado");
        when(service.update(any(), any())).thenReturn(Optional.of(actualizado));
        mockMvc.perform(put("/api/perfiles/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Actualizado"));
    }

    @Test
    void actualizarInexistenteDevuelve404() throws Exception {
        when(service.update(any(), any())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/perfiles/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body()))
            .andExpect(status().isNotFound());
    }

    @Test
    void eliminarExistenteDevuelve204() throws Exception {
        when(service.delete(1L)).thenReturn(true);
        mockMvc.perform(delete("/api/perfiles/1")).andExpect(status().isNoContent());
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        when(service.delete(1L)).thenReturn(false);
        mockMvc.perform(delete("/api/perfiles/1")).andExpect(status().isNotFound());
    }

    @Test
    void listarHabilidadesDePerfilExistenteDevuelve200() throws Exception {
        when(service.findHabilidadesByPerfilId(1L)).thenReturn(Optional.of(List.of(habilidad(10L))));
        mockMvc.perform(get("/api/perfiles/1/habilidades"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Java"));
    }

    @Test
    void listarHabilidadesDePerfilInexistenteDevuelve404() throws Exception {
        when(service.findHabilidadesByPerfilId(99L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/perfiles/99/habilidades"))
            .andExpect(status().isNotFound());
    }

    @Test
    void agregarHabilidadValidaDevuelve201() throws Exception {
        when(service.addHabilidad(eq(1L), any())).thenReturn(Optional.of(habilidad(10L)));
        mockMvc.perform(post("/api/perfiles/1/habilidades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(habilidad(null))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void agregarHabilidadAPerfilInexistenteDevuelve404() throws Exception {
        when(service.addHabilidad(eq(99L), any())).thenReturn(Optional.empty());
        mockMvc.perform(post("/api/perfiles/99/habilidades")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(habilidad(null))))
            .andExpect(status().isNotFound());
    }

    @Test
    void agregarHabilidadInvalidaDevuelve400() throws Exception {
        mockMvc.perform(post("/api/perfiles/1/habilidades")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void eliminarHabilidadExistenteDevuelve204() throws Exception {
        when(service.deleteHabilidad(1L, 10L)).thenReturn(true);
        mockMvc.perform(delete("/api/perfiles/1/habilidades/10"))
            .andExpect(status().isNoContent());
    }

    @Test
    void eliminarHabilidadInexistenteDevuelve404() throws Exception {
        when(service.deleteHabilidad(1L, 99L)).thenReturn(false);
        mockMvc.perform(delete("/api/perfiles/1/habilidades/99"))
            .andExpect(status().isNotFound());
    }
}
