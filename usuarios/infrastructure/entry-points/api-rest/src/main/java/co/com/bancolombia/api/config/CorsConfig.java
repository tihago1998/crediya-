package co.com.bancolombia.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * Configuración de CORS (Cross-Origin Resource Sharing) para la API.
 *
 * <p>Permite que un frontend alojado en otro origen (por ejemplo, Angular en
 * {@code http://localhost:4200}) consuma la API desde el navegador.</p>
 */
@Configuration
public class CorsConfig {

    /**
     * Registra el filtro CORS con la máxima prioridad, para que se ejecute antes que cualquier otro.
     *
     * @param origins orígenes permitidos, leídos de la propiedad {@code cors.allowed-origins}
     *                (lista separada por comas en {@code application.yaml}).
     * @return el filtro registrado; aplica a todas las rutas ({@code /**}), con métodos
     *         {@code GET} y {@code POST}, cualquier cabecera y credenciales habilitadas.
     */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter(@Value("${cors.allowed-origins}") List<String> origins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("POST", "GET")); // TODO: Check others required methods
        config.setAllowedHeaders(List.of(CorsConfiguration.ALL));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        final FilterRegistrationBean<CorsFilter> corsFilter = new FilterRegistrationBean<>(new CorsFilter(source));
        corsFilter.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return corsFilter;
    }
}
