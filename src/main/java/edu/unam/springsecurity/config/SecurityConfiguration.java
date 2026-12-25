package edu.unam.springsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            ClientRegistrationRepository clientes) throws Exception {
        // Cierra la sesión aquí y también en Keycloak (end_session_endpoint).
        var salirDeKeycloak = new OidcClientInitiatedLogoutSuccessHandler(clientes);
        salirDeKeycloak.setPostLogoutRedirectUri("{baseUrl}/");

        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/", "/error").permitAll()
                        .requestMatchers("/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2Login(login -> login
                        .loginPage("/")
                        .defaultSuccessUrl("/perfil"))
                .logout(logout -> logout
                        .logoutSuccessHandler(salirDeKeycloak));
        return http.build();
    }
}
