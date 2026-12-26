package edu.unam.springsecurity.system;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Un servidor local hace el papel de las tres APIs: la prueba no necesita internet. */
@SpringBootTest(properties = {"spring.http.clients.read-timeout=500ms"})
@AutoConfigureMockMvc
class ApisExternasTest {

    private static final List<String> peticiones = new CopyOnWriteArrayList<>();
    private static final ExecutorService hilos = Executors.newCachedThreadPool();
    private static final HttpServer api = iniciar();

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void direcciones(DynamicPropertyRegistry registro) {
        String url = "http://localhost:" + api.getAddress().getPort();
        registro.add("apis.pokeapi", () -> url);
        registro.add("apis.rickmorty", () -> url);
        registro.add("apis.petstore", () -> url);
    }

    private static HttpServer iniciar() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.setExecutor(hilos);
            servidor.createContext("/", intercambio -> {
                String peticion = intercambio.getRequestMethod() + " " + intercambio.getRequestURI();
                String cuerpo = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                peticiones.add(peticion + (cuerpo.isEmpty() ? "" : " " + cuerpo));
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
        return switch (peticion) {
            case "GET /pokemon/pikachu" -> """
                    {"id":25,"name":"pikachu","height":4,"weight":60,"base_experience":112,
                     "sprites":{"front_default":"https://img.test/25.png","front_shiny":"https://img.test/25s.png"},
                     "types":[{"slot":1,"type":{"name":"electric","url":"x"}}],
                     "abilities":[{"ability":{"name":"lightning-rod","url":"x"},"is_hidden":true,"slot":3}],
                     "moves":[{"move":{"name":"thunder-punch","url":"x"},"version_group_details":[]}],
                     "stats":[{"base_stat":90,"effort":2,"stat":{"name":"speed","url":"x"}}]}""";
            case "GET /pokemon/lento" -> {
                dormir();
                yield "{}";
            }
            case "GET /character/1" -> personaje("Rick Sanchez");
            case "GET /character/?name=morty%20smith" -> """
                    {"info":{"count":1,"pages":1},"results":[%s]}""".formatted(personaje("Morty Smith"));
            case "GET /pet/findByStatus?status=available" -> """
                    [{"id":7,"name":"Firulais","photoUrls":[],"tags":[],"status":"available"}]""";
            case "GET /pet/7" -> """
                    {"id":7,"name":"Firulais","category":{"id":1,"name":"Perros"},"status":"available"}""";
            case "POST /pet", "PUT /pet", "DELETE /pet/7" -> "{}";
            default -> null;
        };
    }

    private static String personaje(String nombre) {
        return """
                {"id":1,"name":"%s","status":"Alive","species":"Human","type":"","gender":"Male",
                 "origin":{"name":"Earth (C-137)","url":"x"},"location":{"name":"Citadel of Ricks","url":"x"},
                 "image":"https://img.test/1.jpeg","episode":["https://img.test/episode/1"]}""".formatted(nombre);
    }

    private static void dormir() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @BeforeEach
    void limpiar() {
        peticiones.clear();
    }

    @AfterAll
    static void apagar() {
        api.stop(0);
        hilos.shutdownNow();
    }

    private static RequestPostProcessor con(String permiso) {
        return user("ana").authorities(new SimpleGrantedAuthority(permiso));
    }

    @Test
    void muestraElPokemon() throws Exception {
        mvc.perform(get("/pokemon").param("nombre", " Pikachu ").with(con("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PIKACHU")))
                .andExpect(content().string(containsString("https://img.test/25.png")))
                .andExpect(content().string(containsString("oculta")));
    }

    @Test
    void noExisteNoEsLoMismoQueNoResponde() throws Exception {
        mvc.perform(get("/pokemon").param("nombre", "inventado").with(con("USER")))
                .andExpect(model().attribute("error", "Pokémon no encontrado"));
        mvc.perform(get("/pokemon").param("nombre", "lento").with(con("USER")))
                .andExpect(model().attribute("error", "PokéAPI no responde. Intenta más tarde."));
    }

    @Test
    void loQueEscribeElUsuarioNoCambiaLaRuta() throws Exception {
        mvc.perform(get("/pokemon").param("nombre", "../character/1").with(con("USER")))
                .andExpect(model().attribute("error", "Pokémon no encontrado"));
        assertThat(peticiones).containsExactly("GET /pokemon/..%2Fcharacter%2F1");
    }

    @Test
    void buscaPersonajePorIdYPorNombre() throws Exception {
        mvc.perform(get("/rickmorty").param("personaje", "1").with(con("USER")))
                .andExpect(content().string(containsString("Rick Sanchez")));
        mvc.perform(get("/rickmorty").param("personaje", "morty smith").with(con("USER")))
                .andExpect(content().string(containsString("Morty Smith")));
        mvc.perform(get("/rickmorty").param("personaje", "nadie").with(con("USER")))
                .andExpect(model().attribute("error", "Personaje no encontrado"));
    }

    @Test
    void soloAdminVeElBotonEliminar() throws Exception {
        mvc.perform(get("/pets").with(con("USER")))
                .andExpect(content().string(containsString("Firulais")))
                .andExpect(content().string(not(containsString("/pets/eliminar/7"))));
        mvc.perform(get("/pets").with(con("ADMIN")))
                .andExpect(content().string(containsString("/pets/eliminar/7")));
    }

    @Test
    void eliminarPidePostTokenYPermiso() throws Exception {
        mvc.perform(get("/pets/eliminar/7").with(con("ADMIN"))).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/pets/eliminar/7").with(con("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(post("/pets/eliminar/7").with(con("USER")).with(csrf())).andExpect(status().isForbidden());
        assertThat(peticiones).isEmpty();

        mvc.perform(post("/pets/eliminar/7").with(con("ADMIN")).with(csrf())).andExpect(redirectedUrl("/pets"));
        assertThat(peticiones).containsExactly("DELETE /pet/7");
    }

    @Test
    void editarConservaLaCategoria() throws Exception {
        mvc.perform(get("/pets/editar/7").with(con("ADMIN"))).andExpect(status().isOk());
        mvc.perform(post("/pets/actualizar").param("id", "7").param("name", "Solovino").param("status", "sold")
                .with(con("ADMIN")).with(csrf())).andExpect(redirectedUrl("/pets"));
        assertThat(peticiones.get(peticiones.size() - 1)).startsWith("PUT /pet").contains("Solovino", "Perros");
    }

    @Test
    void siPetStoreFallaLaPaginaAbreConAviso() throws Exception {
        mvc.perform(get("/pets").param("status", "otro").with(con("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PetStore no responde")));
    }
}
