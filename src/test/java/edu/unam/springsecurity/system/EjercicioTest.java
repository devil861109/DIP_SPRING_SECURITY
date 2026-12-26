package edu.unam.springsecurity.system;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Hay una prueba por ejercicio y al empezar están en rojo. Elige dos ejercicios:
 * terminas cuando sus pruebas quedan en verde. Un servidor local hace el papel de las APIs.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EjercicioTest {
    private static final List<String> peticiones = new CopyOnWriteArrayList<>();
    private static final HttpServer api = iniciar();

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void limpiar() {
        peticiones.clear();
    }

    @Test
    @DisplayName("1. Muestra todos los personajes de la búsqueda")
    void ejercicio1() throws Exception {
        mvc.perform(get("/rickmorty").param("personaje", "rick").with(con("USER")))
                .andExpect(content().string(containsString("Rick Sanchez")))
                .andExpect(content().string(containsString("Adjudicator Rick")));
    }

    @Test
    @DisplayName("2. Botones Anterior y Siguiente, con el parámetro page")
    void ejercicio2() throws Exception {
        mvc.perform(get("/rickmorty").param("personaje", "rick").with(con("USER")))
                .andExpect(content().string(containsString("Siguiente")))
                .andExpect(content().string(not(containsString("Anterior"))));
        mvc.perform(get("/rickmorty").param("personaje", "rick").param("page", "2").with(con("USER")))
                .andExpect(content().string(containsString("Toxic Rick")))
                .andExpect(content().string(containsString("Anterior")))
                .andExpect(content().string(not(containsString("Siguiente"))));
    }

    @Test
    @DisplayName("3. Un Pokémon ya consultado sale del caché")
    void ejercicio3() throws Exception {
        for (String nombre : List.of("ditto", "Ditto", " DITTO ")) {
            mvc.perform(get("/pokemon").param("nombre", nombre).with(con("USER"))).andExpect(status().isOk());
        }
        assertThat(peticiones).containsExactly("GET /pokemon/ditto");
    }

    @Test
    @DisplayName("4. Solo ADMIN crea y edita mascotas")
    void ejercicio4() throws Exception {
        for (String ruta : List.of("/pets/crear", "/pets/editar/7")) {
            mvc.perform(get(ruta).with(con("USER"))).andExpect(status().isForbidden());
            mvc.perform(get(ruta).with(con("ADMIN"))).andExpect(status().isOk());
        }
        for (String ruta : List.of("/pets/guardar", "/pets/actualizar")) {
            mvc.perform(post(ruta).param("id", "7").param("name", "X").with(con("USER")).with(csrf()))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get("/pets").with(con("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/pets/crear"))))
                .andExpect(content().string(not(containsString("/pets/editar/7"))));
    }

    private static RequestPostProcessor con(String permiso) {
        return user("ana").authorities(new SimpleGrantedAuthority(permiso));
    }

    @DynamicPropertySource
    static void direcciones(DynamicPropertyRegistry registro) {
        String url = "http://localhost:" + api.getAddress().getPort();
        registro.add("apis.pokeapi", () -> url);
        registro.add("apis.rickmorty", () -> url);
        registro.add("apis.petstore", () -> url);
    }

    @AfterAll
    static void apagar() {
        api.stop(0);
    }

    private static HttpServer iniciar() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/", intercambio -> {
                String peticion = intercambio.getRequestMethod() + " " + intercambio.getRequestURI();
                peticiones.add(peticion);
                String json = respuesta(peticion);
                byte[] datos = (json == null ? "{}" : json).getBytes(StandardCharsets.UTF_8);
                intercambio.getResponseHeaders().add("Content-Type", "application/json");
                intercambio.sendResponseHeaders(json == null ? 404 : 200, datos.length);
                intercambio.getResponseBody().write(datos);
                intercambio.close();
            });
            servidor.start();
            return servidor;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String respuesta(String peticion) {
        if (peticion.startsWith("GET /character/?") && peticion.contains("name=rick")) {
            return peticion.contains("page=2")
                    ? pagina("null", "\"x\"", personaje(3, "Toxic Rick"))
                    : pagina("\"x\"", "null", personaje(1, "Rick Sanchez") + "," + personaje(2, "Adjudicator Rick"));
        }
        return switch (peticion) {
            case "GET /pokemon/ditto" -> """
                    {"id":132,"name":"ditto","height":3,"weight":40,
                     "sprites":{"front_default":"https://img.test/132.png","front_shiny":"https://img.test/132s.png"},
                     "types":[],"abilities":[],"moves":[],"stats":[]}""";
            case "GET /pet/findByStatus?status=available" -> """
                    [{"id":7,"name":"Firulais","photoUrls":[],"tags":[],"status":"available"}]""";
            case "GET /pet/7" -> """
                    {"id":7,"name":"Firulais","photoUrls":[],"tags":[],"status":"available"}""";
            default -> null;
        };
    }

    private static String pagina(String next, String prev, String personajes) {
        return """
                {"info":{"count":3,"pages":2,"next":%s,"prev":%s},"results":[%s]}""".formatted(next, prev, personajes);
    }

    private static String personaje(int id, String nombre) {
        return """
                {"id":%d,"name":"%s","status":"Alive","species":"Human","type":"","gender":"Male",
                 "origin":{"name":"Earth (C-137)","url":"x"},"location":{"name":"Citadel of Ricks","url":"x"},
                 "image":"https://img.test/%d.jpeg","episode":["https://img.test/episode/1"]}""".formatted(id, nombre, id);
    }
}
