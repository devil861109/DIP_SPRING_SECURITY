package edu.unam.springsecurity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"GITHUB_CLIENT_ID=prueba", "GITHUB_CLIENT_SECRET=prueba"})
class SpringSecurityApplicationTests {

    @Test
    void contextLoads() {
    }
}
