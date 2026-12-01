package cl.martini.contenidos.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

/** Error de negocio con codigo HTTP; el handler global lo convierte en {"error":..., "campos":{...}}. */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> campos;

    public ApiException(HttpStatus status, String mensaje) {
        this(status, mensaje, Map.of());
    }

    public ApiException(HttpStatus status, String mensaje, Map<String, String> campos) {
        super(mensaje);
        this.status = status;
        this.campos = campos;
    }
}
