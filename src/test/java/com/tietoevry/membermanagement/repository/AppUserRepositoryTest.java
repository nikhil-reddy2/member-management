package com.tietoevry.membermanagement.repository;

import com.tietoevry.membermanagement.entity.user.AppUser;
import com.tietoevry.membermanagement.entity.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AppUserRepositoryTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void saveAndFindById() {
        Role role = new Role();
        role.setName("ROLE_USER");
        Role savedRole = roleRepository.save(role);

        AppUser user = new AppUser();
        user.setUsername("john");
        user.setPasswordHash("hash");
        user.setRole(savedRole);

        AppUser savedUser = appUserRepository.save(user);

        Optional<AppUser> found = appUserRepository.findById(savedUser.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("john");
        assertThat(found.get().getRole().getName()).isEqualTo("ROLE_USER");
    }

    @Test
    void findByUsername_returnsUser() {
        Role role = new Role();
        role.setName("ROLE_ADMIN");
        Role savedRole = roleRepository.save(role);

        AppUser user = new AppUser();
        user.setUsername("admin");
        user.setPasswordHash("hash");
        user.setRole(savedRole);
        appUserRepository.save(user);

        Optional<AppUser> found = appUserRepository.findByUsername("admin");
        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("admin");
    }

    @Test
    void deleteById_removesUser() {
        Role role = new Role();
        role.setName("ROLE_DELETE");
        Role savedRole = roleRepository.save(role);

        AppUser user = new AppUser();
        user.setUsername("temp");
        user.setPasswordHash("hash");
        user.setRole(savedRole);

        AppUser saved = appUserRepository.save(user);

        appUserRepository.deleteById(saved.getId());

        assertThat(appUserRepository.findById(saved.getId())).isEmpty();
    }
}
