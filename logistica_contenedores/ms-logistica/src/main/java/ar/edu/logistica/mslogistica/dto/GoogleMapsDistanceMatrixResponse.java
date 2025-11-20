package ar.edu.logistica.mslogistica.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTOs para mapear la respuesta JSON de Google Maps Distance Matrix API.
 * 
 * Estructura de respuesta:
 * {
 *   "rows": [
 *     {
 *       "elements": [
 *         {
 *           "distance": { "text": "5.2 km", "value": 5200 },
 *           "duration": { "text": "15 mins", "value": 900 },
 *           "status": "OK"
 *         }
 *       ]
 *     }
 *   ],
 *   "status": "OK"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GoogleMapsDistanceMatrixResponse {
    
    @JsonProperty("rows")
    private List<Row> rows;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("error_message")
    private String errorMessage;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Row {
        @JsonProperty("elements")
        private List<Element> elements;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Element {
        @JsonProperty("distance")
        private Distance distance;
        
        @JsonProperty("duration")
        private Duration duration;
        
        @JsonProperty("status")
        private String status;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Distance {
        @JsonProperty("text")
        private String text;
        
        @JsonProperty("value")
        private Integer value; // distancia en metros
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Duration {
        @JsonProperty("text")
        private String text;
        
        @JsonProperty("value")
        private Integer value; // duración en segundos
    }
}
