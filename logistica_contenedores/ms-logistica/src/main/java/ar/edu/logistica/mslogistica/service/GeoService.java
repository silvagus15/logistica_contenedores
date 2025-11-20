package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.DistanciaDTO;
import ar.edu.logistica.mslogistica.dto.GoogleMapsDistanceMatrixResponse;
import ar.edu.logistica.mslogistica.exception.ExternalApiException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Servicio para integración con Google Maps Distance Matrix API.
 * Calcula distancias y tiempos de viaje entre dos puntos geográficos.
 * 
 * Soporta tanto coordenadas como direcciones de texto.
 * Cuando no hay API key configurada, retorna datos simulados para testing.
 */
@Service
@RequiredArgsConstructor
public class GeoService {

    private static final Logger log = LoggerFactory.getLogger(GeoService.class);

    private static final String GOOGLE_MAPS_API_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";

    @Value("${logistica.google-maps-key}")
    private String apiKey;

    private final RestClient restClient;

    /**
     * Calcula la distancia y duración entre dos puntos usando coordenadas.
     *
     * @param latOrigen Latitud del origen
     * @param lonOrigen Longitud del origen
     * @param latDestino Latitud del destino
     * @param lonDestino Longitud del destino
     * @return DistanciaDTO con los datos calculados
     */
    public DistanciaDTO calcularDistancia(
            BigDecimal latOrigen, BigDecimal lonOrigen,
            BigDecimal latDestino, BigDecimal lonDestino
    ) {
        log.info("Calculando distancia desde ({},{}) hasta ({},{})",
                latOrigen, lonOrigen, latDestino, lonDestino);

        String origen = latOrigen + "," + lonOrigen;
        String destino = latDestino + "," + lonDestino;
        
        return calcularDistanciaInterno(origen, destino);
    }

    /**
     * Calcula la distancia y duración entre dos direcciones de texto.
     *
     * @param direccionOrigen Dirección de origen (ej: "Av. Corrientes 1234, Buenos Aires")
     * @param direccionDestino Dirección de destino
     * @return DistanciaDTO con los datos calculados
     */
    public DistanciaDTO calcularDistanciaPorDireccion(String direccionOrigen, String direccionDestino) {
        log.info("Calculando distancia desde '{}' hasta '{}'", direccionOrigen, direccionDestino);
        return calcularDistanciaInterno(direccionOrigen, direccionDestino);
    }
    
    /**
     * Método interno que realiza la llamada a Google Maps API.
     */
    private DistanciaDTO calcularDistanciaInterno(String origen, String destino) {
        // Validar API key
        if (apiKey == null || apiKey.equals("FAKE_KEY") || apiKey.isBlank()) {
            log.warn("API Key de Google Maps no configurada. Retornando datos de prueba.");
            return crearRespuestaPrueba(origen, destino);
        }

        try {
            String url = String.format(
                    "%s?origins=%s&destinations=%s&key=%s&units=metric&language=es",
                    GOOGLE_MAPS_API_URL,
                    origen.replace(" ", "+"),
                    destino.replace(" ", "+"),
                    apiKey
            );
            
            log.debug("Llamando a Google Maps API (key oculta)");

            GoogleMapsDistanceMatrixResponse response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(GoogleMapsDistanceMatrixResponse.class);

            return procesarRespuesta(origen, destino, response);

        } catch (Exception e) {
            log.error("Error al calcular distancia con Google Maps", e);
            throw new ExternalApiException("Error al calcular distancia: " + e.getMessage(), e);
        }
    }
    
    /**
     * Procesa la respuesta de Google Maps y la convierte a DistanciaDTO.
     */
    private DistanciaDTO procesarRespuesta(String origen, String destino, 
                                          GoogleMapsDistanceMatrixResponse response) {
        // Validar respuesta
        if (response == null) {
            throw new ExternalApiException("Respuesta nula de Google Maps API");
        }
        
        if (!"OK".equals(response.getStatus())) {
            log.error("Error en Google Maps API. Status: {}, Error: {}", 
                     response.getStatus(), response.getErrorMessage());
            return crearRespuestaError(origen, destino, response.getStatus(), response.getErrorMessage());
        }
        
        // Extraer datos de la respuesta
        if (response.getRows() == null || response.getRows().isEmpty()) {
            throw new ExternalApiException("Respuesta sin datos de Google Maps API");
        }
        
        GoogleMapsDistanceMatrixResponse.Row row = response.getRows().get(0);
        if (row.getElements() == null || row.getElements().isEmpty()) {
            throw new ExternalApiException("Respuesta sin elementos de Google Maps API");
        }
        
        GoogleMapsDistanceMatrixResponse.Element element = row.getElements().get(0);
        
        if (!"OK".equals(element.getStatus())) {
            log.warn("No se pudo calcular la distancia. Status del elemento: {}", element.getStatus());
            return crearRespuestaError(origen, destino, element.getStatus(), 
                "No se encontró ruta entre origen y destino");
        }
        
        // Convertir a DTO
        return mapearRespuesta(origen, destino, element);
    }
    
    /**
     * Mapea el elemento de respuesta de Google Maps a nuestro DTO.
     */
    private DistanciaDTO mapearRespuesta(String origen, String destino, 
                                         GoogleMapsDistanceMatrixResponse.Element element) {
        // Extraer valores
        Integer distanciaMetros = element.getDistance().getValue();
        Integer duracionSegundos = element.getDuration().getValue();
        
        // Convertir a unidades apropiadas
        BigDecimal distanciaKm = BigDecimal.valueOf(distanciaMetros)
                .divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
        
        Integer duracionMinutos = duracionSegundos / 60;
        
        BigDecimal duracionHoras = BigDecimal.valueOf(duracionSegundos)
                .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP);
        
        log.info("Distancia calculada: {} km, Duración: {} minutos", distanciaKm, duracionMinutos);
        
        return DistanciaDTO.builder()
                .origen(origen)
                .destino(destino)
                .distanciaKm(distanciaKm)
                .distanciaTexto(element.getDistance().getText())
                .duracionHoras(duracionHoras)
                .duracionMinutos(duracionMinutos)
                .duracionTexto(element.getDuration().getText())
                .exitoso(true)
                .estado("OK")
                .build();
    }
    
    /**
     * Crea una respuesta de error.
     */
    private DistanciaDTO crearRespuestaError(String origen, String destino, 
                                            String estado, String mensajeError) {
        return DistanciaDTO.builder()
                .origen(origen)
                .destino(destino)
                .distanciaKm(BigDecimal.ZERO)
                .distanciaTexto("N/A")
                .duracionHoras(BigDecimal.ZERO)
                .duracionMinutos(0)
                .duracionTexto("N/A")
                .exitoso(false)
                .estado(estado)
                .mensajeError(mensajeError)
                .build();
    }
    
    /**
     * Crea una respuesta de prueba cuando no hay API key configurada.
     * Genera datos simulados basados en las direcciones.
     */
    private DistanciaDTO crearRespuestaPrueba(String origen, String destino) {
        log.info("Generando datos de prueba para origen: {}, destino: {}", origen, destino);
        
        // Generar datos simulados basados en hash de las direcciones
        int hash = Math.abs((origen + destino).hashCode());
        BigDecimal distanciaKm = BigDecimal.valueOf(10 + (hash % 200)); // Entre 10 y 210 km
        BigDecimal duracionHoras = distanciaKm.divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP); // ~60 km/h promedio
        Integer duracionMinutos = duracionHoras.multiply(BigDecimal.valueOf(60)).intValue();
        
        return DistanciaDTO.builder()
                .origen(origen)
                .destino(destino)
                .distanciaKm(distanciaKm)
                .distanciaTexto(distanciaKm + " km")
                .duracionHoras(duracionHoras)
                .duracionMinutos(duracionMinutos)
                .duracionTexto(duracionMinutos + " mins")
                .exitoso(true)
                .estado("OK_MOCK")
                .mensajeError("Usando datos de prueba (API key no configurada)")
                .build();
    }
}
