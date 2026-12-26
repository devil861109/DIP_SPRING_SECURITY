package edu.unam.springsecurity.security;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((authz) -> authz
                        .requestMatchers("/", "/index", "/login", "/error", "/css/**", "/favicon.ico", "/build/**", "/images/**", "/vendors/**").permitAll()
                        .requestMatchers("/user").hasAnyRole("USER")
                        .requestMatchers("/admin", "/actuator/**").hasAnyRole("ADMIN")
                        .anyRequest().authenticated()
                )
                //.formLogin(Customizer.withDefaults());
                .formLogin(login -> login
                        .defaultSuccessUrl("/")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder(MeterRegistry registro) {
        // Pon aqui el costo que elegiste al medir
        return new EncoderMedido(new BCryptPasswordEncoder(11), registro);
    }

    @Bean
    UserDetailsManager inMemoryUserDetailsManager(PasswordEncoder encoder) {
        var user1 = User.withUsername("user").password(encoder.encode("password")).roles("USER").build();
        var user2 = User.withUsername("admin").password(encoder.encode("password")).roles("USER", "ADMIN").build();
        return new InMemoryUserDetailsManager(user1, user2);
    }
}
