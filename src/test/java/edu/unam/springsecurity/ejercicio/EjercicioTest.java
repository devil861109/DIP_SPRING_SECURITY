package edu.unam.springsecurity.ejercicio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/** Al empezar está en rojo. Terminas cuando todo queda en verde. Usa el directorio del paso 10.1. */
@SpringBootTest
class EjercicioTest {
    private static final MockEnvironment CONFIGURACION = new MockEnvironment()
            .withProperty("directorio.url", "ldaps://dir.empresa.mx:636")
            .withProperty("directorio.usuario", "cn=lector,dc=empresa,dc=mx")
            .withProperty("directorio.contrasena", "solo-para-la-prueba");

    @Autowired
    private LdapTemplate ldap;

    @Test
    void uno_viajaCifrado() {
        assertThat(DirectorioEmpresa.conexion(CONFIGURACION).getUrls()).containsExactly("ldaps://dir.empresa.mx:636");
    }

    @Test
    void dos_entraConUnaCuentaQueSoloLee() {
        assertThat(DirectorioEmpresa.conexion(CONFIGURACION).getUserDn()).startsWith("cn=lector");
    }

    @Test
    void tres_laContrasenaLlegaDeLaConfiguracion() {
        assertThat(DirectorioEmpresa.conexion(CONFIGURACION).getPassword()).isEqualTo("solo-para-la-prueba");
    }

    @Test
    void cuatro_elFiltroNoSePuedeAlterar() {
        assertThat(DirectorioEmpresa.buscar(ldap, "pramirez")).hasSize(1);
        assertThat(DirectorioEmpresa.buscar(ldap, "*")).as("un asterisco no debe traer a todos").isEmpty();
    }
}
