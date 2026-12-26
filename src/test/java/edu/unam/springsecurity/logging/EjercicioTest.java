package edu.unam.springsecurity.logging;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. */
@SpringBootTest(properties = "logging.level.org.springframework.security=INFO")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class EjercicioTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void quedaRegistroDeQuienEntro(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("user@unam.mx").password("user"));
        assertThat(consola).contains("login correcto usuario=user@unam.mx");
    }

    @Test
    void elFalloEsWarnYNoDiceElUsuario(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("noexiste@unam.mx").password("mala"));
        assertThat(consola.getOut().lines())
                .anyMatch(l -> l.contains("WARN") && l.contains("login fallido motivo="))
                .noneMatch(l -> l.contains("login fallido") && l.contains("noexiste"));
    }

    @Test
    void cadaPeticionTieneSuNumero(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("user@unam.mx").password("mala"));
        mvc.perform(formLogin().user("user@unam.mx").password("mala"));
        Matcher m = Pattern.compile("\\[([0-9a-f]{8})].*login fallido").matcher(consola.getOut());
        assertThat(m.find()).as("primer intento con [requestId]").isTrue();
        String primero = m.group(1);
        assertThat(m.find()).as("segundo intento con [requestId]").isTrue();
        assertThat(m.group(1)).isNotEqualTo(primero);
    }

    @Test
    void buscarAlUsuarioYaNoSaleEnInfo(CapturedOutput consola) throws Exception {
        mvc.perform(formLogin().user("user@unam.mx").password("user"));
        assertThat(consola.getOut().lines())
                .noneMatch(l -> l.contains("INFO") && l.contains("loadUserByUsername"));
    }
}
