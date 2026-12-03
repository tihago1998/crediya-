package co.com.bancolombia.jpa.config;

import lombok.Builder;
import lombok.Getter;

/**
 * Credenciales de conexión a la base de datos (URL, usuario y contraseña).
 *
 * <p>Se construye en {@link JpaConfig#dbSecret} a partir de las propiedades
 * {@code spring.datasource.*}. Aislarlas en un objeto permite, más adelante, obtenerlas de un
 * gestor de secretos sin cambiar la configuración del {@code DataSource}.</p>
 */
@Builder
@Getter
public class DBSecret {
    private final String url;
    private final String username;
    private final String password;

}
