package edu.unam.springsecurity.security;

import edu.unam.springsecurity.security.jwt.JWTAuthenticationFilter;
import edu.unam.springsecurity.security.jwt.JWTTokenProvider;
import edu.unam.springsecurity.security.jwt.JWTUsernameAndPasswordAuthenticationFilter;
import edu.unam.springsecurity.security.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import java.security.SecureRandom;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    //OJO
    @Autowired
    //private UserDetailsService uds;
    private UserDetailsServiceImpl uds;
    @Autowired
    private JWTTokenProvider tokenProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        //se declara, se manda a llamar aqui o se inyecta
        JWTAuthenticationFilter jwtFilter = new JWTAuthenticationFilter(tokenProvider, uds);
        http
                .authorizeHttpRequests((authz) -> authz
                        .requestMatchers("/user").hasAnyAuthority("USER")
                        .requestMatchers("/admin").hasAnyAuthority("ADMIN")
                        .requestMatchers("/api/**").permitAll()
                        // Un 403 pasa por /error. Si /error pide token, el cliente termina viendo un 401.
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/v1/**").authenticated()
                        .anyRequest().authenticated()
                )
                .addFilter(new JWTUsernameAndPasswordAuthenticationFilter(authenticationManager, tokenProvider))
                .addFilterAfter(jwtFilter, JWTUsernameAndPasswordAuthenticationFilter.class)
                // Sin token o con uno caducado: 401, para que el cliente sepa que debe renovarlo.
                // Con token pero sin permiso sigue siendo 403.
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        ;
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(11, new SecureRandom());
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(uds);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        //your AuthenticationProvider must return UserDetails object
        return new ProviderManager(authenticationProvider());
    }

    // EJERCICIO: escribe aquí el bean corsConfigurationSource.
    // Da permiso a http://localhost:5500, con GET y POST, y con las cabeceras Authorization y Content-Type.
    // La línea .cors() de arriba lo va a usar.
}
