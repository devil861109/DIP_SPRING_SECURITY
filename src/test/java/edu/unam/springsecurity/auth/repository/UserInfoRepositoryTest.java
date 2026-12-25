package edu.unam.springsecurity.auth.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import edu.unam.springsecurity.auth.model.UserInfo;
import edu.unam.springsecurity.auth.model.UserInfoRole;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Rollback(false)
@TestMethodOrder(MethodOrderer.MethodName.class) // primero crea, despues lee
class UserInfoRepositoryTest {
    private final TestEntityManager testEntityManager;
    private final UserInfoRepository userInfoRepository;

    @Autowired
    public UserInfoRepositoryTest(TestEntityManager testEntityManager, UserInfoRepository userInfoRepository) {
        this.testEntityManager = testEntityManager;
        this.userInfoRepository = userInfoRepository;
    }

    @Test
    public void testCreateUser() {
        UserInfo user = new UserInfo();
        user.setUseFirstName("Alfonso");
        user.setUseLastName("Rivero");
        user.setUseEmail("user@unam.mx");
        user.setUsePasswd("asdf1234"); //user
        user.setUseIdStatus(1);
        user.setUseCreatedBy(1L);
        user.setUseModifiedBy(1L);
        // Si ya existe (segunda corrida o datos del script SQL), la prueba se omite
        assumeTrue(userInfoRepository.findByUseEmail(user.getUseEmail()) == null);
        UserInfo savedUser = userInfoRepository.save(user);
        UserInfo existUser = testEntityManager.find(UserInfo.class, savedUser.getUseId());
        assertThat(user.getUseEmail()).isEqualTo(existUser.getUseEmail());
    }

    @Test
    public void testReadUser() {
        UserInfo user = new UserInfo();
        user.setUseEmail("user@unam.mx");
        Optional<UserInfo> userInfo = userInfoRepository.findById(1L);
        if (userInfo.isPresent()) {
            UserInfo savedUser = userInfo.get();
            UserInfo existUser = testEntityManager.find(UserInfo.class, savedUser.getUseId());
            assertThat(user.getUseEmail()).isEqualTo(existUser.getUseEmail());
        } else
            assertThat(user.getUseEmail()).isEqualTo(null);
    }

    @Test
    public void testCreateUser2() {
        UserInfo user = new UserInfo();
        user.setUseFirstName("Gregorio");
        user.setUseLastName("Duarte");
        user.setUseEmail("admin@unam.mx");
        user.setUsePasswd("asdf1234"); //user
        user.setUseIdStatus(1);
        user.setUseCreatedBy(1L);
        user.setUseModifiedBy(1L);
        // Si ya existe (segunda corrida o datos del script SQL), la prueba se omite
        assumeTrue(userInfoRepository.findByUseEmail(user.getUseEmail()) == null);
        UserInfo savedUser = userInfoRepository.save(user);
        UserInfo existUser = testEntityManager.find(UserInfo.class, savedUser.getUseId());
        assertThat(user.getUseEmail()).isEqualTo(existUser.getUseEmail());
    }

    @Test
    public void testRoleCreationUser() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(11, new SecureRandom());
        Set<UserInfoRole> roles = new HashSet<>();
        UserInfoRole role = new UserInfoRole();
        role.setUsrId(1L);
        roles.add(role);
        Optional<UserInfo> userInfo = userInfoRepository.findById(1L);
        if (userInfo.isPresent()) {
            UserInfo user = userInfo.get();
            user.setUseInfoRoles(roles);
            user.setUsePasswd(passwordEncoder.encode("user"));// user
            userInfoRepository.save(user);
            System.out.println("User updated with roles");
        }
    }

    @Test
    public void testRoleCreationUser2() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(11, new SecureRandom());
        Set <UserInfoRole> roles = new HashSet<>();
        UserInfoRole role = new UserInfoRole();
        role.setUsrId(2L);
        roles.add(role);
        Optional<UserInfo> userInfo = userInfoRepository.findById(2L);
        if (userInfo.isPresent()) {
            UserInfo user = userInfo.get();
            user.setUseInfoRoles(roles);
            user.setUsePasswd(passwordEncoder.encode("admin"));// admin
            userInfoRepository.save(user);
            System.out.println("User updated with roles");
        }
    }
}
