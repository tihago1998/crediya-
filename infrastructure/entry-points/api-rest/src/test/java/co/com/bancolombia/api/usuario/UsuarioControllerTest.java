package co.com.bancolombia.api.usuario;

import co.com.bancolombia.api.error.ManejadorGlobalExcepciones;
import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.usecase.registrarusuario.RegistrarUsuarioUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de la capa HTTP de {@link UsuarioController} junto con {@link ManejadorGlobalExcepciones}.
 *
 * <p>Usa MockMvc en modo standalone (sin levantar Spring completo) y simula el caso de uso, para
 * verificar códigos HTTP, cabeceras y el formato JSON de respuestas exitosas y de error.</p>
 */
@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private static final String URL = "/api/v1/usuarios";
    private static final String CUERPO_VALIDO = """
            {
              "nombres": "Ana",
              "apellidos": "Gómez",
              "fecha_nacimiento": "1990-05-20",
              "direccion": "Calle 1",
              "telefono": "3001234567",
              "correo_electronico": "ana@correo.com",
              "salario_base": 2500000
            }
            """;

    @Mock
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UsuarioController(registrarUsuarioUseCase))
                .setControllerAdvice(new ManejadorGlobalExcepciones())
                .build();
    }

    /** Registro exitoso: 201, cabecera {@code Location} y cuerpo en snake_case. */
    @Test
    void registraUsuarioYRetorna201() throws Exception {
        when(registrarUsuarioUseCase.registrar(any())).thenAnswer(inv ->
                inv.<Usuario>getArgument(0).toBuilder().id(1L).build());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/usuarios/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombres").value("Ana"))
                .andExpect(jsonPath("$.fecha_nacimiento").value("1990-05-20"))
                .andExpect(jsonPath("$.correo_electronico").value("ana@correo.com"))
                .andExpect(jsonPath("$.salario_base").value(2500000));
    }

    /** Error de validación de negocio: 400 {@code DATOS_INVALIDOS} con la lista de errores y la ruta. */
    @Test
    void retorna400ConErroresDeValidacion() throws Exception {
        when(registrarUsuarioUseCase.registrar(any())).thenThrow(
                new DatosInvalidosException(List.of("El campo nombres es obligatorio")));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DATOS_INVALIDOS"))
                .andExpect(jsonPath("$.errores", hasSize(1)))
                .andExpect(jsonPath("$.ruta").value(URL));
    }

    /** Correo duplicado: 409 {@code CORREO_YA_REGISTRADO}. */
    @Test
    void retorna409SiElCorreoYaExiste() throws Exception {
        when(registrarUsuarioUseCase.registrar(any())).thenThrow(new CorreoYaRegistradoException());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CORREO_YA_REGISTRADO"));
    }

    /**
     * Tipo de dato incorrecto en el JSON: 400 {@code FORMATO_INVALIDO} indicando el campo,
     * sin llegar a invocar el caso de uso.
     */
    @Test
    void retorna400SiElSalarioNoEsNumerico() throws Exception {
        String cuerpo = CUERPO_VALIDO.replace("2500000", "\"mucho\"");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FORMATO_INVALIDO"))
                .andExpect(jsonPath("$.errores[0]").value(containsString("salario_base")));
        verifyNoInteractions(registrarUsuarioUseCase);
    }

    /** JSON con sintaxis inválida: 400 {@code FORMATO_INVALIDO}. */
    @Test
    void retorna400SiElJsonEstaMalFormado() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FORMATO_INVALIDO"));
    }

    /** Error inesperado: 500 con mensaje genérico, sin filtrar el mensaje técnico al cliente. */
    @Test
    void retorna500SinExponerDetallesInternos() throws Exception {
        when(registrarUsuarioUseCase.registrar(any())).thenThrow(new IllegalStateException("conexión perdida"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(CUERPO_VALIDO))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERROR_INTERNO"))
                .andExpect(jsonPath("$.mensaje").value(containsString("error inesperado")));
    }

    /** Método HTTP no soportado (GET): 405 con el mismo formato de error. */
    @Test
    void retorna405ConFormatoUniforme() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    /** Content-Type distinto de JSON: 415 con el mismo formato de error. */
    @Test
    void retorna415SiNoEsJson() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("hola"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
