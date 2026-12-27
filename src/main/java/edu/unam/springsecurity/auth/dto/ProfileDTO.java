package edu.unam.springsecurity.auth.dto;

import edu.unam.springsecurity.auth.model.UserInfo;

/** Lo que la API cuenta de un usuario. La contraseña no está, ni cifrada. */
public record ProfileDTO(Long id, String name, String email) {
    public static ProfileDTO of(UserInfo user) {
        return new ProfileDTO(user.getUseId(), user.getFullName(), user.getUseEmail());
    }
}
