package ar.edu.logistica.mslogistica.exception;

/**
 * Excepción lanzada cuando hay errores en la comunicación con APIs externas.
 * Por ejemplo: Google Maps API, servicios de terceros, etc.
 */
public class ExternalApiException extends RuntimeException {
    
    public ExternalApiException(String mensaje) {
        super(mensaje);
    }
    
    public ExternalApiException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
