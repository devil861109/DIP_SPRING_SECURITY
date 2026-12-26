package edu.unam.springsecurity.ejercicio;

import org.springframework.core.env.Environment;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

import java.util.List;

/** EJERCICIO: encuentra y corrige los cuatro problemas. La aplicación no usa esta clase. */
public class DirectorioEmpresa {

    /** En env ya están directorio.url, directorio.usuario y directorio.contrasena. */
    public static LdapContextSource conexion(Environment env) {
        var contextSource = new LdapContextSource();
        contextSource.setUrl("ldap://dir.empresa.mx:389");
        contextSource.setUserDn("cn=admin,dc=empresa,dc=mx");
        contextSource.setPassword("Admin2024");
        return contextSource;
    }

    /** Devuelve el nombre (cn) de quien tenga ese uid. */
    public static List<String> buscar(LdapTemplate ldap, String usuario) {
        String filtro = "(uid=" + usuario + ")";
        return ldap.search("ou=usuarios,dc=unam,dc=org", filtro,
                (AttributesMapper<String>) datos -> (String) datos.get("cn").get());
    }
}
