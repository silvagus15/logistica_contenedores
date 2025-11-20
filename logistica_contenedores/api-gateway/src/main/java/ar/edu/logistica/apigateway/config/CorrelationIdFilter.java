package ar.edu.logistica.apigateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Reactive WebFilter para gestionar el Correlation ID en el API Gateway.
 * Reemplaza el filtro basado en Servlet por uno compatible con WebFlux.
 */
@Component
@Order(1)
public class CorrelationIdFilter implements WebFilter {

    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders().getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
            logger.info("API Gateway: Generado nuevo Correlation ID: {}", correlationId);
        } else {
            logger.debug("API Gateway: Usando Correlation ID existente: {}", correlationId);
        }

        // Poner en MDC para logs (nota: en entornos reactivos MDC es más complejo,
        // esto funciona para logs sin cambios de hilo intensos; para un trazado
        // reactivo completo considerar reactor-context y hooks de MDC).
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

        // Añadir header al response para que el cliente lo reciba
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);

        return chain.filter(exchange).doFinally(signalType -> MDC.remove(CORRELATION_ID_MDC_KEY));
    }
}
