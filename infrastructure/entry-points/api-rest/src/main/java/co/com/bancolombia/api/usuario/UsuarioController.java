package co.com.bancolombia.api.usuario;

import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.usecase.registrarusuario.RegistrarUsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Punto de entrada REST para la gestión de usuarios ({@code /api/v1/usuarios}).
 *
 * <p>Solo traduce HTTP ↔ dominio: convierte el JSON en {@link Usuario}, invoca el caso de uso y
 * devuelve la respuesta. Las validaciones viven en {@link RegistrarUsuarioUseCase} y los errores
 * los traduce {@code ManejadorGlobalExcepciones}.</p>
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UsuarioController {

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;

    /**
     * {@code POST /api/v1/usuarios} — registra un nuevo usuario (HU1).
     *
     * <p>Respuestas posibles:</p>
     * <ul>
     *   <li><b>201 Created</b>: usuario registrado; incluye la cabecera {@code Location}
     *       ({@code /api/v1/usuarios/{id}}) y el usuario creado en el cuerpo.</li>
     *   <li><b>400 Bad Request</b>: datos inválidos o JSON mal formado.</li>
     *   <li><b>409 Conflict</b>: el correo electrónico ya está registrado.</li>
     *   <li><b>415 Unsupported Media Type</b>: el cuerpo no es {@code application/json}.</li>
     * </ul>
     *
     * @param request datos del usuario en formato JSON (campos en snake_case).
     * @return el usuario registrado con su {@code id}.
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> registrar(@RequestBody UsuarioRequest request) {
        log.info("POST /api/v1/usuarios - solicitud de registro recibida");
        Usuario registrado = registrarUsuarioUseCase.registrar(request.toDomain());
        log.info("POST /api/v1/usuarios - usuario registrado con id {}", registrado.getId());
        return ResponseEntity
                .created(URI.create("/api/v1/usuarios/" + registrado.getId()))
                .body(UsuarioResponse.fromDomain(registrado));
    }
}
