package edu.unam.springsecurity.logging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Al empezar esta en rojo. Terminas cuando todo queda en verde. */
@SpringBootTest(properties = {
        "spring.security.user.password=clave-de-prueba",
        "logging.level.org.springframework.security=INFO"})
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class EjercicioTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void elSaludoDiceQuienLoPidio(CapturedOutput consola) throws Exception {
        mvc.perform(get("/auth/welcome").with(user("ana")));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("INFO") && l.contains("saludo para ana"));
    }

    @Test
    void elPagoQuedaEnInfoSinTarjetaNiRuido(CapturedOutput consola) throws Exception {
        mvc.perform(get("/pedidos/512/pagar").with(user("ana")));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("INFO") && l.contains("pedido pagado id=512"))
                .noneMatch(l -> l.contains("4111111111111111"))
                .noneMatch(l -> l.contains("Entrando a pagar"));
    }

    @Test
    void elErrorDiceQuePedidoYPorQue(CapturedOutput consola) throws Exception {
        mvc.perform(get("/pedidos/500/pagar").with(user("ana")));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("ERROR") && l.contains("no se pudo pagar id=500"));
        assertThat(consola).as("la excepcion completa, con su stack trace")
                .contains("IllegalStateException: El banco no respondio")
                .contains("at edu.unam.springsecurity.controller.PedidoController");
    }

    @Test
    void quedaRegistroDeQuienEntro(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("user").password("clave-de-prueba"));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("INFO") && l.contains("login correcto usuario=user"));
    }

    @Test
    void elFalloEsWarnYNoDiceElUsuario(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("noexiste").password("mala"));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("WARN") && l.contains("login fallido motivo="))
                .noneMatch(l -> l.contains("login fallido") && l.contains("noexiste"));
    }

    @Test
    void cadaPeticionTieneSuNumero(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("user").password("mala"));
        mvc.perform(formLogin().user("user").password("mala"));
        Matcher m = Pattern.compile("\\[([0-9a-f]{8})].*login fallido").matcher(consola.getOut());
        assertThat(m.find()).as("primer intento con [requestId]").isTrue();
        String primero = m.group(1);
        assertThat(m.find()).as("segundo intento con [requestId]").isTrue();
        assertThat(m.group(1)).isNotEqualTo(primero);
    }
}
