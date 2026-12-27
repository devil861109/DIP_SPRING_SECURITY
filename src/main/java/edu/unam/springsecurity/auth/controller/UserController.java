package edu.unam.springsecurity.auth.controller;

import edu.unam.springsecurity.auth.dto.ProfileDTO;
import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import edu.unam.springsecurity.security.model.UserDetailsImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/users")
public class UserController {
    private final UserInfoRepository userInfoRepository;

    // Pasa quien pide su propio id, o quien tiene el permiso ADMIN.
    @GetMapping("/{id}")
    @PreAuthorize("#id == principal.id or hasAuthority('ADMIN')")
    public ResponseEntity<ProfileDTO> getUser(@PathVariable Long id) {
        return ResponseEntity.of(userInfoRepository.findById(id).map(ProfileDTO::of));
    }

    // Sin id en la ruta: no hay ningún número que cambiar.
    @GetMapping("/me")
    public ResponseEntity<ProfileDTO> getMe(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.of(userInfoRepository.findById(user.getId()).map(ProfileDTO::of));
    }
}
