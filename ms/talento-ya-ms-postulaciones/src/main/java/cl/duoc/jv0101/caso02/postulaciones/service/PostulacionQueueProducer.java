package cl.duoc.jv0101.caso02.postulaciones.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import cl.duoc.jv0101.caso02.postulaciones.dto.PostulacionEvent;
import cl.duoc.jv0101.caso02.postulaciones.model.Postulacion;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

/**
 * Productor asincrono que publica eventos de postulacion en AWS SQS.
 */
@Service
public class PostulacionQueueProducer {

    private static final Logger log = LoggerFactory.getLogger(PostulacionQueueProducer.class);

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final String queueUrl;

    public PostulacionQueueProducer(
            ObjectProvider<SqsClient> sqsClientProvider,
            ObjectMapper objectMapper,
            @Value("${aws.sqs.queue-url:}") String queueUrl) {
        this.sqsClient = sqsClientProvider.getIfAvailable();
        this.objectMapper = objectMapper;
        this.queueUrl = queueUrl;
    }

    public String enviarPostulacion(Postulacion postulacion) {
        PostulacionEvent event = new PostulacionEvent(
                postulacion.getId(),
                postulacion.getNombre(),
                postulacion.getOferta(),
                postulacion.getEstado(),
                "PostulacionCreada",
                Instant.now().toString());
        String payload = serializar(event);

        if (sqsClient == null || queueUrl == null || queueUrl.isBlank()) {
            log.info("SQS deshabilitado o sin queue-url; evento omitido localmente: {}", payload);
            return "LOCAL-NOOP";
        }

        SendMessageRequest request = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(payload)
                .messageAttributes(Map.of(
                        "eventType", MessageAttributeValue.builder()
                                .dataType("String")
                                .stringValue("PostulacionCreada")
                                .build(),
                        "source", MessageAttributeValue.builder()
                                .dataType("String")
                                .stringValue("postulaciones-svc")
                                .build()))
                .build();

        SendMessageResponse response = sqsClient.sendMessage(request);
        log.info("Postulacion {} enviada a SQS. messageId={}", postulacion.getId(), response.messageId());
        return response.messageId();
    }

    private String serializar(PostulacionEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Error serializando evento de postulacion", ex);
        }
    }
}
