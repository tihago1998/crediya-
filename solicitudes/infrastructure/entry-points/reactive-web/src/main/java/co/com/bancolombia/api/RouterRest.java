package co.com.bancolombia.api;

import co.com.bancolombia.api.solicitud.SolicitudHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

/** Rutas de la API: asocia cada URL con el método del handler que la atiende. */
@Configuration
public class RouterRest {

    @Bean
    public RouterFunction<ServerResponse> rutas(SolicitudHandler solicitudHandler) {
        return route(POST("/api/v1/solicitud"), solicitudHandler::registrar);
    }
}
