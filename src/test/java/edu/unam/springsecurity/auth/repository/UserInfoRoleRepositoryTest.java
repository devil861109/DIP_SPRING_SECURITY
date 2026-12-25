package edu.unam.springsecurity.auth.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import edu.unam.springsecurity.auth.model.UserInfoRole;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.annotation.Rollback;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Rollback(false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class) // USER debe quedar con id 1 y ADMIN con id 2
class UserInfoRoleRepositoryTest {
    private final TestEntityManager testEntityManager;
    private final UserInfoRoleRepository userInfoRoleRepository;

    @Autowired
    public UserInfoRoleRepositoryTest(TestEntityManager testEntityManager, UserInfoRoleRepository userInfoRoleRepository) {
        this.testEntityManager = testEntityManager;
        this.userInfoRoleRepository = userInfoRoleRepository;
    }

    @Test
    @Order(1)
    public void testCreateUser() {
        UserInfoRole role = new UserInfoRole();
        role.setUsrRoleName("USER");
        role.setUsrIdStatus(1);
        role.setUsrCreatedBy(1L);
        role.setUsrModifiedBy(1L);
        // Si ya existe (segunda corrida o datos del script SQL), la prueba se omite
        assumeTrue(userInfoRoleRepository.findByUsrRoleName(role.getUsrRoleName()) == null);
        UserInfoRole savedRole = userInfoRoleRepository.save(role);
        UserInfoRole existRole = testEntityManager.find(UserInfoRole.class, savedRole.getUsrId());
        assertThat(role.getUsrId()).isEqualTo(existRole.getUsrId());
    }

    @Test
    @Order(2)
    public void testCreateAdmin() {
        UserInfoRole role = new UserInfoRole();
        role.setUsrRoleName("ADMIN");
        role.setUsrIdStatus(1);
        role.setUsrCreatedBy(1L);
        role.setUsrModifiedBy(1L);
        // Si ya existe (segunda corrida o datos del script SQL), la prueba se omite
        assumeTrue(userInfoRoleRepository.findByUsrRoleName(role.getUsrRoleName()) == null);
        UserInfoRole savedRole = userInfoRoleRepository.save(role);
        UserInfoRole existRole = testEntityManager.find(UserInfoRole.class, savedRole.getUsrId());
        assertThat(role.getUsrId()).isEqualTo(existRole.getUsrId());
    }
}