package edu.unam.springsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(KeycloakDePrueba.class)
class SpringSecurityApplicationTests {

    @Test
    void contextLoads() {
    }
}
