package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.DistanciaDTO;
import ar.edu.logistica.mslogistica.service.GeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controller para integración con Google Maps Distance Matrix API.
 * Endpoints para calcular distancias y tiempos de viaje entre ubicaciones.
 * 
 * Soporta cálculo por coordenadas geográficas o direcciones de texto.
 * Todos los roles autenticados pueden usar estos endpoints.
 */
@RestController
@RequestMapping("/logistica/geo")
@RequiredArgsConstructor
@Tag(name = "Geolocalización", description = "APIs para cálculo de distancias con Google Maps Distance Matrix")
// @SecurityRequirement(name = "bearer-jwt") // Temporalmente desactivado para testing
public class GeoController {

    private final GeoService geoService;

    /**
     * Calcula la distancia entre dos puntos usando coordenadas geográficas.
     * 
     * Ejemplo de prueba con Buenos Aires:
     * - Obelisco: lat=-34.603722, lon=-58.381592
     * - Casa Rosada: lat=-34.608418, lon=-58.370301
     * 
     * @param latOrigen Latitud del punto de origen (ej: -34.603722)
     * @param lonOrigen Longitud del punto de origen (ej: -58.381592)
     * @param latDestino Latitud del punto de destino (ej: -34.608418)
     * @param lonDestino Longitud del punto de destino (ej: -58.370301)
     * @return DistanciaDTO con distancia en km y duración en horas/minutos
     */
    @GetMapping("/coordenadas")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA', 'CLIENTE')") // Temporalmente desactivado
    @Operation(
        summary = "Calcular distancia por coordenadas",
        description = "Calcula distancia y tiempo de viaje entre dos puntos usando latitud y longitud. " +
                     "Utiliza Google Maps Distance Matrix API para obtener datos reales de rutas."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Distancia calculada exitosamente",
                    content = @Content(schema = @Schema(implementation = DistanciaDTO.class))),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "500", description = "Error al conectar con Google Maps API")
    })
    public ResponseEntity<DistanciaDTO> calcularPorCoordenadas(
            @Parameter(description = "Latitud del origen", example = "-34.603722", required = true)
            @RequestParam("latOrigen") BigDecimal latOrigen,
            
            @Parameter(description = "Longitud del origen", example = "-58.381592", required = true)
            @RequestParam("lonOrigen") BigDecimal lonOrigen,
            
            @Parameter(description = "Latitud del destino", example = "-34.608418", required = true)
            @RequestParam("latDestino") BigDecimal latDestino,
            
            @Parameter(description = "Longitud del destino", example = "-58.370301", required = true)
            @RequestParam("lonDestino") BigDecimal lonDestino
    ) {
        DistanciaDTO resultado = geoService.calcularDistancia(latOrigen, lonOrigen, latDestino, lonDestino);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Calcula la distancia entre dos direcciones de texto.
     * 
     * Ejemplo de prueba:
     * - origen: "Av. Corrientes 1234, Buenos Aires, Argentina"
     * - destino: "Av. 9 de Julio 1000, Buenos Aires, Argentina"
     * 
     * @param origen Dirección completa del punto de origen
     * @param destino Dirección completa del punto de destino
     * @return DistanciaDTO con distancia en km y duración en horas/minutos
     */
    @GetMapping("/direcciones")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA', 'CLIENTE')") // Temporalmente desactivado
    @Operation(
        summary = "Calcular distancia por direcciones",
        description = "Calcula distancia y tiempo de viaje entre dos direcciones de texto. " +
                     "Google Maps geocodifica automáticamente las direcciones antes de calcular la ruta."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Distancia calculada exitosamente",
                    content = @Content(schema = @Schema(implementation = DistanciaDTO.class))),
        @ApiResponse(responseCode = "400", description = "Direcciones inválidas o incompletas"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "404", description = "No se encontró ruta entre las direcciones"),
        @ApiResponse(responseCode = "500", description = "Error al conectar con Google Maps API")
    })
    public ResponseEntity<DistanciaDTO> calcularPorDirecciones(
            @Parameter(description = "Dirección completa del origen", 
                      example = "Av. Corrientes 1234, Buenos Aires, Argentina", 
                      required = true)
            @RequestParam("origen") String origen,
            
            @Parameter(description = "Dirección completa del destino", 
                      example = "Av. 9 de Julio 1000, Buenos Aires, Argentina", 
                      required = true)
            @RequestParam("destino") String destino
    ) {
        DistanciaDTO resultado = geoService.calcularDistanciaPorDireccion(origen, destino);
        return ResponseEntity.ok(resultado);
    }

    /**
     * Endpoint de prueba rápida con valores hardcodeados.
     * Calcula la distancia entre el Obelisco y Casa Rosada en Buenos Aires.
     * 
     * Útil para verificar que la integración con Google Maps funciona correctamente.
     * Si no hay API key configurada, retorna datos simulados.
     * 
     * @return DistanciaDTO con distancia aproximada de 1.5 km entre Obelisco y Casa Rosada
     */
    @GetMapping("/test-buenos-aires")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA', 'CLIENTE')") // Temporalmente desactivado
    @Operation(
        summary = "Test rápido Buenos Aires",
        description = "Prueba con coordenadas fijas: Obelisco → Casa Rosada. " +
                     "Útil para verificar la integración sin necesidad de parámetros. " +
                     "Distancia esperada: ~1.5 km, ~4 minutos."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Test ejecutado exitosamente",
                    content = @Content(schema = @Schema(implementation = DistanciaDTO.class))),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "500", description = "Error al conectar con Google Maps API")
    })
    public ResponseEntity<DistanciaDTO> testBuenosAires() {
        // Obelisco: Plaza de la República
        BigDecimal latOrigen = new BigDecimal("-34.603722");
        BigDecimal lonOrigen = new BigDecimal("-58.381592");
        
        // Casa Rosada: Sede del Poder Ejecutivo
        BigDecimal latDestino = new BigDecimal("-34.608418");
        BigDecimal lonDestino = new BigDecimal("-58.370301");
        
        DistanciaDTO resultado = geoService.calcularDistancia(latOrigen, lonOrigen, latDestino, lonDestino);
        return ResponseEntity.ok(resultado);
    }
}
