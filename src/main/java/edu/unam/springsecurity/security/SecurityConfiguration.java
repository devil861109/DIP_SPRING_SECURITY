package edu.unam.springsecurity.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.web.SecurityFilterChain;

/**
 * LDAP con UnboundID: el servidor corre dentro de la aplicacion y se carga con ldap-data.ldif.
 * No hay que instalar nada aparte.
 */
@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .formLogin(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Autenticacion por bind: la aplicacion intenta conectarse al LDAP con el usuario y la contrasena
     * del formulario. Si el servidor acepta, el usuario es valido. La aplicacion nunca lee userPassword.
     */
    @Bean
    public AuthenticationManager authenticationManager(BaseLdapPathContextSource contextSource) {
        // Los grupos de LDAP se convierten en roles: developers se vuelve ROLE_DEVELOPERS
        DefaultLdapAuthoritiesPopulator roles =
                new DefaultLdapAuthoritiesPopulator(contextSource, "ou=groups,dc=springframework,dc=org");
        roles.setGroupSearchFilter("(uniqueMember={0})");     // el LDIF usa groupOfUniqueNames

        LdapBindAuthenticationManagerFactory factory = new LdapBindAuthenticationManagerFactory(contextSource);
        factory.setUserDnPatterns("uid={0},ou=people,dc=springframework,dc=org");
        factory.setLdapAuthoritiesPopulator(roles);
        return factory.createAuthenticationManager();
    }
}
