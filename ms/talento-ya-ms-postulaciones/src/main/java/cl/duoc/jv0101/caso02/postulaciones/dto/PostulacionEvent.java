package cl.duoc.jv0101.caso02.postulaciones.dto;

/**
 * Evento emitido hacia AWS SQS al registrarse una nueva postulacion.
 */
public record PostulacionEvent(
        Long id,
        String nombre,
        String oferta,
        String estado,
        String evento,
        String timestamp) {
}
