package edu.unam.springsecurity.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((authz) -> authz
                        // En este paso todavia no hay usuarios: las vistas se dejan publicas una por una.
                        // Nunca "/**": abriria tambien las rutas que se agreguen despues.
                        .requestMatchers("/", "/index", "/user", "/admin", "/error", "/auth/**", "/css/**", "/favicon.ico").permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}
