package ar.edu.logistica.mscontenedores.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Filtro para gestionar el Correlation ID en cada petición HTTP.
 * Este ID permite rastrear una petición a través de todos los microservicios
 * en los logs, facilitando el debugging y el análisis de flujos completos.
 * 
 * El Correlation ID se obtiene del header 'X-Correlation-Id', o se genera 
 * uno nuevo si no existe. Se agrega al MDC (Mapped Diagnostic Context) 
 * para que esté disponible en todos los logs de la petición.
 */
@Component
@Order(1)
public class CorrelationIdFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            // Obtener o generar el Correlation ID
            String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
            if (correlationId == null || correlationId.isBlank()) {
                correlationId = UUID.randomUUID().toString();
                logger.debug("Generado nuevo Correlation ID: {}", correlationId);
            } else {
                logger.debug("Usando Correlation ID existente: {}", correlationId);
            }

            // Agregar al MDC para que esté disponible en todos los logs
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);

            // Agregar al response header para propagación
            httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);

            // Continuar con la cadena de filtros
            chain.doFilter(request, response);

        } finally {
            // Limpiar el MDC al finalizar la petición (evitar memory leaks)
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }
}
