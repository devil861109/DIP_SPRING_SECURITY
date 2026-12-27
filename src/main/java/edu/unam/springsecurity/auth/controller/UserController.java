package edu.unam.springsecurity.auth.controller;

import edu.unam.springsecurity.auth.dto.ProfileDTO;
import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/users")
public class UserController {
    private final UserInfoRepository userInfoRepository;

    // EJERCICIO, parte 1: hoy cualquiera con token puede pedir el id de otra persona.
    // Agrega la regla: solo si el id es el suyo, o si tiene el permiso ADMIN.
    @GetMapping("/{id}")
    public ResponseEntity<ProfileDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.of(userInfoRepository.findById(id).map(ProfileDTO::of));
    }

    // EJERCICIO, parte 2: escribe GET /v1/users/me.
    // No recibe ningún id. Responde con los datos de quien trae el token.
}
