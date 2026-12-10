package cl.duoc.jv0101.caso02.postulaciones.config;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

/**
 * Configuracion condicional del cliente AWS SQS (soporta AWS real y LocalStack).
 */
@Configuration
public class SqsConfig {

    @Bean
    @ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
    public SqsClient sqsClient(
            @Value("${aws.region:us-east-1}") String region,
            @Value("${aws.sqs.endpoint-override:}") String endpointOverride) {
        SqsClientBuilder builder = SqsClient.builder()
                .region(Region.of(region));
        if (endpointOverride != null && !endpointOverride.isBlank()) {
            builder.endpointOverride(URI.create(endpointOverride));
        }
        return builder.build();
    }
}
