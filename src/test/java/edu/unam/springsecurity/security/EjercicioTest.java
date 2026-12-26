package edu.unam.springsecurity.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Al empezar, la primera prueba está en rojo: falta el bean corsConfigurationSource. */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    private static final String PERMITIDO = "http://localhost:5500";

    @Autowired
    private MockMvc mvc;

    @Test
    void laPaginaPermitidaPuedeLeer() throws Exception {
        mvc.perform(get("/").header("Origin", PERMITIDO))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PERMITIDO));
        mvc.perform(options("/user").header("Origin", PERMITIDO).header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", PERMITIDO));
    }

    @Test
    void otraPaginaNoPuede() throws Exception {
        mvc.perform(options("/user").header("Origin", "http://malo.test").header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    /** localhost y 127.0.0.1 llegan a la misma computadora, pero son orígenes distintos. */
    @Test
    void la127001EsOtroOrigen() throws Exception {
        mvc.perform(get("/").header("Origin", "http://127.0.0.1:5500"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
