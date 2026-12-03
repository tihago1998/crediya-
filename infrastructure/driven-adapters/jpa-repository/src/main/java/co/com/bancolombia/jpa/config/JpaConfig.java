package co.com.bancolombia.jpa.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Configuración de la capa de persistencia JPA/Hibernate sobre PostgreSQL.
 *
 * <p>Define tres beans: las credenciales ({@link DBSecret}), el pool de conexiones Hikari
 * ({@link DataSource}) y la fábrica de {@code EntityManager} que escanea las entidades del paquete
 * {@code co.com.bancolombia.jpa}.</p>
 */
@Configuration
public class JpaConfig {

    /**
     * Lee las credenciales de {@code spring.datasource.url/username/password}
     * (en {@code application.yaml}, sobreescribibles con {@code DB_URL}, {@code DB_USERNAME}
     * y {@code DB_PASSWORD}).
     */
    @Bean
    public DBSecret dbSecret(Environment env) {
        return DBSecret.builder()
                .url(env.getProperty("spring.datasource.url"))
                .username(env.getProperty("spring.datasource.username"))
                .password(env.getProperty("spring.datasource.password"))
                .build();
    }

    /**
     * Crea el pool de conexiones Hikari con las credenciales y el driver configurados.
     */
    @Bean
    public DataSource datasource(DBSecret secret, @Value("${spring.datasource.driverClassName}") String driverClass) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(secret.getUrl());
        config.setUsername(secret.getUsername());
        config.setPassword(secret.getPassword());
        config.setDriverClassName(driverClass);
        return new HikariDataSource(config);
    }

    /**
     * Crea la fábrica de {@code EntityManager} con Hibernate.
     *
     * <p>Usa {@code hbm2ddl.auto=update}, por lo que Hibernate crea/actualiza la tabla
     * {@code usuarios} automáticamente al arrancar. Útil en desarrollo; en producción conviene
     * reemplazarlo por migraciones (Flyway/Liquibase).</p>
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource,
            @Value("${spring.jpa.databasePlatform}") String dialect) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("co.com.bancolombia.jpa");

        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);

        Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", dialect);
        properties.setProperty("hibernate.hbm2ddl.auto", "update"); // TODO: remove this for non auto create schema
        em.setJpaProperties(properties);

        return em;
    }
}
