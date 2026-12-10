package cl.duoc.jv0101.caso02.postulaciones;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import cl.duoc.jv0101.caso02.postulaciones.model.Postulacion;
import cl.duoc.jv0101.caso02.postulaciones.service.PostulacionQueueProducer;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostulacionQueueProducerTest {

    private Postulacion muestra() {
        Postulacion p = new Postulacion();
        p.setId(10L);
        p.setNombre("Ana Perez");
        p.setOferta("Dev Java Cloud");
        p.setEstado("EN_COLA");
        return p;
    }

    @SuppressWarnings("unchecked")
    private ObjectProvider<SqsClient> provider(SqsClient client) {
        ObjectProvider<SqsClient> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(client);
        return provider;
    }

    @Test
    void omiteEnvioCuandoSqsEstaDeshabilitado() {
        PostulacionQueueProducer producer = new PostulacionQueueProducer(
                provider(null), new ObjectMapper(), "");
        assertThat(producer.enviarPostulacion(muestra())).isEqualTo("LOCAL-NOOP");
    }

    @Test
    void omiteEnvioCuandoQueueUrlEstaVacia() {
        SqsClient client = mock(SqsClient.class);
        PostulacionQueueProducer producer = new PostulacionQueueProducer(
                provider(client), new ObjectMapper(), "   ");
        assertThat(producer.enviarPostulacion(muestra())).isEqualTo("LOCAL-NOOP");
    }

    @Test
    void enviaMensajeCuandoSqsEstaHabilitado() {
        SqsClient client = mock(SqsClient.class);
        when(client.sendMessage(any(SendMessageRequest.class)))
                .thenReturn(SendMessageResponse.builder().messageId("msg-123").build());

        PostulacionQueueProducer producer = new PostulacionQueueProducer(
                provider(client),
                new ObjectMapper(),
                "https://sqs.us-east-1.amazonaws.com/123456789012/talentoya-postulaciones");

        String messageId = producer.enviarPostulacion(muestra());
        assertThat(messageId).isEqualTo("msg-123");
        verify(client).sendMessage(any(SendMessageRequest.class));
    }

    @Test
    void lanzaExcepcionSiFallaSerializacion() throws Exception {
        ObjectMapper failingMapper = mock(ObjectMapper.class);
        when(failingMapper.writeValueAsString(any()))
                .thenThrow(new JsonProcessingException("boom") {});

        PostulacionQueueProducer producer = new PostulacionQueueProducer(
                provider(null), failingMapper, "");

        assertThatThrownBy(() -> producer.enviarPostulacion(muestra()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Error serializando");
    }
}
