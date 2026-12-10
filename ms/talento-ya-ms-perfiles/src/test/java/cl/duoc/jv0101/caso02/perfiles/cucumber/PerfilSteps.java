package cl.duoc.jv0101.caso02.perfiles.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import cl.duoc.jv0101.caso02.perfiles.model.Habilidad;
import cl.duoc.jv0101.caso02.perfiles.model.Perfil;

import static org.assertj.core.api.Assertions.assertThat;

public class PerfilSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    private Long id;
    private Long habilidadId;
    private ResponseEntity<Perfil> respuesta;
    private ResponseEntity<Void> respuestaVoid;

    private String url() {
        return "http://localhost:" + port + "/api/perfiles";
    }

    private HttpEntity<Map<String, String>> body(String nombre) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(Map.of("nombre", nombre), headers);
    }

    @Given("el servicio {string} está disponible")
    public void servicioDisponible(String servicio) {
        ResponseEntity<Perfil[]> listado = rest.getForEntity(url(), Perfil[].class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @When("consulto el listado de {string}")
    public void consultarListado(String recurso) {
        ResponseEntity<Perfil[]> listado = rest.getForEntity(url(), Perfil[].class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Then("el listado responde con código {int}")
    public void listadoCodigo(int codigo) {
        assertThat(codigo).isEqualTo(200);
    }

    @Given("un nuevo {string} con nombre {string}")
    public void crearRecurso(String recurso, String nombre) {
        ResponseEntity<Perfil> creado = rest.postForEntity(
                url(), body(nombre), Perfil.class);
        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        id = creado.getBody().getId();
    }

    @When("consulto el {string} recién creado")
    public void consultarCreado(String recurso) {
        respuesta = rest.getForEntity(url() + "/" + id, Perfil.class);
    }

    @Then("el recurso tiene nombre {string} y código {int}")
    public void recursoConNombre(String nombre, int codigo) {
        assertThat(respuesta.getStatusCode().value()).isEqualTo(codigo);
        assertThat(respuesta.getBody().getNombre()).isEqualTo(nombre);
    }

    @When("actualizo el {string} con nombre {string}")
    public void actualizar(String recurso, String nombre) {
        respuesta = rest.exchange(url() + "/" + id, HttpMethod.PUT, body(nombre), Perfil.class);
    }

    @Then("el recurso queda con nombre {string} y código {int}")
    public void recursoActualizado(String nombre, int codigo) {
        assertThat(respuesta.getStatusCode().value()).isEqualTo(codigo);
        assertThat(respuesta.getBody().getNombre()).isEqualTo(nombre);
    }

    @When("elimino el {string}")
    public void eliminar(String recurso) {
        respuestaVoid = rest.exchange(url() + "/" + id, HttpMethod.DELETE, null, Void.class);
    }

    @Then("la eliminación responde con código {int}")
    public void eliminarCodigo(int codigo) {
        assertThat(respuestaVoid.getStatusCode().value()).isEqualTo(codigo);
    }

    @Then("al consultar el {string} eliminado responde {int}")
    public void consultarEliminado(String recurso, int codigo) {
        ResponseEntity<Perfil> noExiste = rest.getForEntity(url() + "/" + id, Perfil.class);
        assertThat(noExiste.getStatusCode().value()).isEqualTo(codigo);
    }

    @When("agrego la habilidad {string} con nivel {string} al perfil")
    public void agregarHabilidad(String nombreHabilidad, String nivel) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(
                Map.of("nombre", nombreHabilidad, "nivel", nivel), headers);
        ResponseEntity<Habilidad> creada = rest.postForEntity(
                url() + "/" + id + "/habilidades", request, Habilidad.class);
        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        habilidadId = creada.getBody().getId();
    }

    @Then("el perfil contiene la habilidad {string}")
    public void perfilContieneHabilidad(String nombreHabilidad) {
        ResponseEntity<Habilidad[]> habilidades = rest.getForEntity(
                url() + "/" + id + "/habilidades", Habilidad[].class);
        assertThat(habilidades.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(habilidades.getBody()).extracting(Habilidad::getNombre).contains(nombreHabilidad);
    }

    @When("elimino esa habilidad del perfil")
    public void eliminarHabilidadDelPerfil() {
        respuestaVoid = rest.exchange(
                url() + "/" + id + "/habilidades/" + habilidadId, HttpMethod.DELETE, null, Void.class);
        assertThat(respuestaVoid.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Then("el perfil ya no tiene habilidades registradas")
    public void perfilSinHabilidades() {
        ResponseEntity<Habilidad[]> habilidades = rest.getForEntity(
                url() + "/" + id + "/habilidades", Habilidad[].class);
        assertThat(habilidades.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(habilidades.getBody()).isEmpty();
    }
}
