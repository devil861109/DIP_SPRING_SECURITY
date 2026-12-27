package edu.unam.springsecurity.security.service;

import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.repository.UserInfoRepository;
import edu.unam.springsecurity.security.model.UserDetailsImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserInfoRepository userInfoRepository;
    private final IntentosDeLogin intentos;

    @Autowired
    public UserDetailsServiceImpl(UserInfoRepository userInfoRepository, IntentosDeLogin intentos) {
        this.userInfoRepository = userInfoRepository;
        this.intentos = intentos;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Security - UserDetailsServiceImpl.loadUserByUsername {}", username);
        UserInfo userInfo = Optional.ofNullable(userInfoRepository.findByUseEmail(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found in database"));
        String userName = userInfo.getUseEmail();
        String password = userInfo.getUsePasswd();//Bcrypt, Scrypt
        List<GrantedAuthority> authorities = userInfo.getUseInfoRoles().stream().map(role ->
                new SimpleGrantedAuthority(role.getUsrRoleName())).collect(Collectors.toList());
        //return new User();
        //ELIJO, si me voy por mi implementacion de UserDetailsImpl o por la de Spring Security (USER)
        //return new User(userName, password, authorities);
        return new UserDetailsImpl(userInfo, intentos.bloqueado(username));
        //return UserDetailsImpl.build2(userInfo);
    }
}
