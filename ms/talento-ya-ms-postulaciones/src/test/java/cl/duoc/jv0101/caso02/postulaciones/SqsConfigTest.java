package cl.duoc.jv0101.caso02.postulaciones;

import org.junit.jupiter.api.Test;
import cl.duoc.jv0101.caso02.postulaciones.config.SqsConfig;
import software.amazon.awssdk.services.sqs.SqsClient;

import static org.assertj.core.api.Assertions.assertThat;

class SqsConfigTest {

    @Test
    void creaClienteSinEndpointOverride() {
        SqsConfig config = new SqsConfig();
        try (SqsClient client = config.sqsClient("us-east-1", "")) {
            assertThat(client).isNotNull();
        }
    }

    @Test
    void creaClienteConEndpointOverride() {
        SqsConfig config = new SqsConfig();
        try (SqsClient client = config.sqsClient("us-east-1", "http://localhost:4566")) {
            assertThat(client).isNotNull();
        }
    }
}
