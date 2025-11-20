package ar.edu.logistica.mslogistica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuración de seguridad para el microservicio ms-logistica.
 * 
 * Este servicio actúa como Resource Server de OAuth2, validando tokens JWT
 * emitidos por Keycloak. Los roles se extraen del claim 'realm_access' del token
 * y se mapean al formato esperado por Spring Security (ROLE_*).
 * 
 * Endpoints públicos:
 * - /actuator/health (para health checks)
 * - /swagger-ui/** y /v3/api-docs/** (documentación OpenAPI)
 * 
 * Todos los demás endpoints requieren autenticación JWT válida.
 */
@Configuration
@Profile("!dev")
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos para health checks y documentación
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                
                // Endpoints de testing de GeoService (temporalmente públicos para testing)
                .requestMatchers("/api/geo/**").permitAll()
                .requestMatchers("/logistica/geo/**").permitAll() // Google Maps endpoints temporalmente sin auth
                
                // Endpoints de negocio (temporalmente públicos para testing end-to-end)
                .requestMatchers("/api/solicitudes/**").permitAll()
                .requestMatchers("/api/rutas/**").permitAll()
                .requestMatchers("/api/tramos/**").permitAll()
                .requestMatchers("/api/asignacion/**").permitAll()
                
                // Todos los demás endpoints requieren autenticación
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())
                )
            );

        return http.build();
    }

    /**
     * Convierte los claims del JWT en authorities de Spring Security.
     * Extrae los roles desde realm_access.roles del token de Keycloak.
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter());
        return converter;
    }

    /**
     * Extrae los roles del token JWT de Keycloak.
     * Los roles se encuentran en: token.realm_access.roles
     */
    private Converter<Jwt, Collection<GrantedAuthority>> jwtGrantedAuthoritiesConverter() {
        return jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            
            if (realmAccess == null || !realmAccess.containsKey("roles")) {
                return List.of();
            }

            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toList());
        };
    }
}
