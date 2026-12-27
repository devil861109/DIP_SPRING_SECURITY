package edu.unam.springsecurity.security.model;

import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.model.UserInfoRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

public class UserDetailsImpl implements UserDetails {
    private Collection<? extends GrantedAuthority> authorities;
    private final UserInfo userInfo;
    private final boolean bloqueado;

    public UserDetailsImpl(UserInfo userInfo) {
        this(userInfo, false);
    }

    public UserDetailsImpl(UserInfo userInfo, boolean bloqueado) {
        this.userInfo = userInfo;
        this.bloqueado = bloqueado;
    }

    public static UserDetailsImpl build(UserInfo user) {
        return new UserDetailsImpl(user);
    }

    public static User build2(UserInfo user) {
        List<GrantedAuthority> authorities = user.getUseInfoRoles().stream().map(role ->
                new SimpleGrantedAuthority(role.getUsrRoleName())).collect(Collectors.toList());
        return new User(
                user.getUseEmail(),
                user.getUsePasswd(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (null == userInfo.getUseInfoRoles()) {
            return Collections.emptySet();
        }
        Set<SimpleGrantedAuthority> grantedAuthorities = new HashSet<>();
        for (UserInfoRole role : userInfo.getUseInfoRoles()) {
            grantedAuthorities.add(new SimpleGrantedAuthority(role.getUsrRoleName()));
        }
        return grantedAuthorities;
    }

    /**
     * getUsername
     * @return username
     */
    @Override
    public String getUsername() {
        return this.userInfo.getUseEmail();
    }

    /**
     * getPassword (OTP)
     * @return password
     */
    @Override
    public String getPassword() {
        return userInfo.getUsePasswd();
    }

    /**
     * getName
     * @return name
     */
    public String getName() {
        return userInfo.getFullName();
    }

    /**
     * getEmail
     * @return email
     */
    public String getEmail() {
        return userInfo.getUseEmail();
    }

    /**
     * isEnabled
     * @return if user is enabled
     */
    @Override
    public boolean isEnabled() {
        return Integer.valueOf(1).equals(userInfo.getUseIdStatus()); // 1 = activo
    }

    /**
     * isAccountNonLocked
     * @return if user is locked
     */
    @Override
    public boolean isAccountNonLocked() {
        return !bloqueado; // 5 contraseñas equivocadas seguidas
    }

    /**
     * isAccountNonExpired
     * @return if account is not expired
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * isCredentialsNonExpired
     * @return if credential is not expired
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

}
