package edu.unam.springsecurity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * GitHub dice quién es la persona. Qué puede hacer en esta aplicación lo decidimos aquí.
 */
@Component
public class RolesDeGitHub implements GrantedAuthoritiesMapper {
    private final Set<String> admins;

    public RolesDeGitHub(@Value("${app.admins}") Set<String> admins) {
        this.admins = admins;
    }

    @Override
    public Collection<? extends GrantedAuthority> mapAuthorities(Collection<? extends GrantedAuthority> authorities) {
        Set<GrantedAuthority> roles = new HashSet<>();
        for (GrantedAuthority authority : authorities) {
            if (authority instanceof OAuth2UserAuthority usuario) {
                roles.add(new SimpleGrantedAuthority("ROLE_USER"));
                if (admins.contains(String.valueOf(usuario.getAttributes().get("login")))) {
                    roles.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                }
            }
        }
        return roles;
    }
}
