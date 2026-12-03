package co.com.bancolombia.api.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * Filtro que agrega cabeceras HTTP de seguridad a todas las respuestas de la API.
 *
 * <ul>
 *   <li>{@code Content-Security-Policy}: solo permite recursos, frames y formularios del mismo origen.</li>
 *   <li>{@code Strict-Transport-Security}: obliga al navegador a usar HTTPS durante un año.</li>
 *   <li>{@code X-Content-Type-Options: nosniff}: evita que el navegador "adivine" el tipo de contenido.</li>
 *   <li>{@code Server} vacío: no revela la tecnología del servidor.</li>
 *   <li>{@code Cache-Control: no-store} y {@code Pragma: no-cache}: evitan que se cacheen datos
 *       sensibles (por ejemplo, datos personales del usuario).</li>
 *   <li>{@code Referrer-Policy}: limita la información de origen enviada a otros sitios.</li>
 * </ul>
 */
@Configuration
@WebFilter("/**")
public class SecurityHeadersFilter implements Filter {

    /** Escribe las cabeceras de seguridad y continúa con la cadena de filtros. */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse header = (HttpServletResponse) response;
        header.setHeader("Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'");
        header.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload");
        header.setHeader("X-Content-Type-Options", "nosniff");
        header.setHeader("Server", "");
        header.setHeader("Cache-Control", "no-store");
        header.setHeader("Pragma", "no-cache");
        header.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        chain.doFilter(request, response);
    }
}
