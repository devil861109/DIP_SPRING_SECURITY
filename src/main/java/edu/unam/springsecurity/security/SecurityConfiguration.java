package edu.unam.springsecurity.security;

import java.util.HashMap;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.ldap.LdapPasswordComparisonAuthenticationManagerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADORES")
                        .requestMatchers("/profesores/**").hasRole("PROFESORES")
                        .requestMatchers("/alumnos/**").hasAnyRole("ALUMNOS", "PROFESORES")
                        .anyRequest().fullyAuthenticated())
                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults());   // para curl y Postman
        return http.build();
    }

    /**
     * Autenticacion por comparacion: la aplicacion lee userPassword y compara la contrasena con el encoder.
     * Se usa aqui porque el LDIF mezcla formatos y hay que elegir el algoritmo en cada usuario.
     * Si tu LDAP valida las contrasenas, prefiere el bind del paso anterior.
     */
    @Bean
    public AuthenticationManager authenticationManager(BaseLdapPathContextSource contextSource) {
        DefaultLdapAuthoritiesPopulator roles =
                new DefaultLdapAuthoritiesPopulator(contextSource, "ou=grupos,dc=unam,dc=org");
        roles.setGroupSearchFilter("(member={0})");          // groupOfNames usa member

        LdapPasswordComparisonAuthenticationManagerFactory factory =
                new LdapPasswordComparisonAuthenticationManagerFactory(contextSource, ldapPasswordEncoder());
        factory.setUserDnPatterns("uid={0},ou=usuarios,dc=unam,dc=org");
        factory.setPasswordAttribute("userPassword");
        factory.setLdapAuthoritiesPopulator(roles);
        return factory.createAuthenticationManager();
    }

    /**
     * Elige el algoritmo segun el prefijo guardado en userPassword:
     *   {CRYPT}$2a$...  -> BCrypt
     *   {SHA256}...     -> SHA-256 en base64
     *   sin prefijo     -> texto plano
     */
    private PasswordEncoder ldapPasswordEncoder() {
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("CRYPT", new BCryptPasswordEncoder());
        encoders.put("SHA256", new LdapSha256PasswordEncoder());
        // NoOpPasswordEncoder va a marcar una advertencia de deprecated.
        // Es intencional: solo existe para validar a los usuarios con contraseña en texto plano de tu LDIF.
        DelegatingPasswordEncoder delegating = new DelegatingPasswordEncoder("CRYPT", encoders);
        delegating.setDefaultPasswordEncoderForMatches(NoOpPasswordEncoder.getInstance());
        return delegating;
    }
}