package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar, tres pruebas están en rojo. Terminas cuando las cuatro quedan en verde. */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    private static final String PERMITIDO = "http://localhost:5500";
    private static final String LOGIN = "/api/auth/login";
    private static final String CONTACTOS = "/v1/contact-type/get-contact-types";

    @Autowired
    private MockMvc mvc;

    @Test
    void tuPaginaPuedeLeerLosContactos() throws Exception {
        preguntar(CONTACTOS, PERMITIDO, "GET", "authorization")
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PERMITIDO));
    }

    /** Pide el origen exacto. Con el asterisco de @CrossOrigin esta prueba sigue en rojo. */
    @Test
    void tuPaginaPuedeEntrar() throws Exception {
        preguntar(LOGIN, PERMITIDO, "POST", "content-type")
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PERMITIDO));
    }

    @Test
    void otraPaginaNoPuedeEntrar() throws Exception {
        preguntar(LOGIN, "http://malo.test", "POST", "content-type")
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    /** localhost y 127.0.0.1 llegan a la misma computadora, pero son orígenes distintos. */
    @Test
    void la127001EsOtroOrigen() throws Exception {
        preguntar(CONTACTOS, "http://127.0.0.1:5500", "GET", "authorization")
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    /** Lo mismo que pregunta el navegador antes de mandar la petición real: el preflight. */
    private ResultActions preguntar(String ruta, String origen, String metodo, String cabecera) throws Exception {
        return mvc.perform(options(ruta)
                .header("Origin", origen)
                .header("Access-Control-Request-Method", metodo)
                .header("Access-Control-Request-Headers", cabecera));
    }
}
