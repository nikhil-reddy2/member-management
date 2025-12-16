package com.tietoevry.membermanagement.repository;

import com.tietoevry.membermanagement.entity.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void saveAndFindById() {
        Role role = new Role();
        role.setName("ROLE_TEST");

        Role saved = roleRepository.save(role);

        Optional<Role> found = roleRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("ROLE_TEST");
    }

    @Test
    void findByName_returnsRole() {
        Role role = new Role();
        role.setName("ROLE_ADMIN");
        roleRepository.save(role);

        Optional<Role> found = roleRepository.findByName("ROLE_ADMIN");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void deleteById_removesRole() {
        Role role = new Role();
        role.setName("ROLE_DELETE_ME");
        Role saved = roleRepository.save(role);

        roleRepository.deleteById(saved.getId());

        assertThat(roleRepository.findById(saved.getId())).isEmpty();
    }
}
