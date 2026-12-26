package edu.unam.springsecurity.ejercicio;

import org.springframework.core.env.Environment;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;

import java.util.List;

/** Los cuatro problemas, corregidos. La aplicación no usa esta clase. */
public class DirectorioEmpresa {

    /** La dirección va con ldaps:// y la cuenta solo necesita leer. Nada de eso se escribe en el código. */
    public static LdapContextSource conexion(Environment env) {
        var contextSource = new LdapContextSource();
        contextSource.setUrl(env.getRequiredProperty("directorio.url"));
        contextSource.setUserDn(env.getRequiredProperty("directorio.usuario"));
        contextSource.setPassword(env.getRequiredProperty("directorio.contrasena"));
        return contextSource;
    }

    /** Devuelve el nombre (cn) de quien tenga ese uid. */
    public static List<String> buscar(LdapTemplate ldap, String usuario) {
        // is() escapa lo que escribio la persona
        LdapQuery consulta = LdapQueryBuilder.query().base("ou=usuarios,dc=unam,dc=org").where("uid").is(usuario);
        return ldap.search(consulta,
                (AttributesMapper<String>) datos -> (String) datos.get("cn").get());
    }
}
