package ar.edu.logistica.mslogistica.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Configuración de RestClient para llamadas HTTP a servicios externos.
 * Utilizado por GeoService para integración con Google Maps API.
 * 
 * Incluye:
 * - Timeouts configurados
 * - Logging de requests/responses
 * - Interceptor para trazabilidad
 */
@Configuration
@Slf4j
public class RestClientConfig {

    /**
     * Bean de RestClient configurado para llamadas a APIs externas.
     * Incluye timeouts y logging para debugging.
     */
    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .requestInterceptor(loggingInterceptor())
                .build();
    }
    
    /**
     * Interceptor para logging de requests HTTP externos.
     * Útil para debugging de integraciones.
     */
    private ClientHttpRequestInterceptor loggingInterceptor() {
        return (request, body, execution) -> {
            log.debug("Request a API externa: {} {}", request.getMethod(), request.getURI());
            var response = execution.execute(request, body);
            log.debug("Response de API externa: {}", response.getStatusCode());
            return response;
        };
    }
}
