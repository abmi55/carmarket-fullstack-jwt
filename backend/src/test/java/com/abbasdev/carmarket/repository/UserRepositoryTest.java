package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByUsernameReturnsMatchWhenUserExists() {
        User user = buildUser("anna", "anna@example.com");
        entityManager.persistAndFlush(user);

        assertTrue(userRepository.findByUsername("anna").isPresent());
        assertFalse(userRepository.findByUsername("missing").isPresent());
    }

    @Test
    void findByEmailReturnsMatchWhenUserExists() {
        User user = buildUser("erik", "erik@example.com");
        entityManager.persistAndFlush(user);

        assertTrue(userRepository.findByEmail("erik@example.com").isPresent());
        assertFalse(userRepository.findByEmail("nope@example.com").isPresent());
    }

    @Test
    void existsByUsernameReturnsTrueForHitAndFalseForMiss() {
        User user = buildUser("maria", "maria@example.com");
        entityManager.persistAndFlush(user);

        assertTrue(userRepository.existsByUsername("maria"));
        assertFalse(userRepository.existsByUsername("other"));
    }

    @Test
    void existsByEmailReturnsTrueForHitAndFalseForMiss() {
        User user = buildUser("kalle", "kalle@example.com");
        entityManager.persistAndFlush(user);

        assertTrue(userRepository.existsByEmail("kalle@example.com"));
        assertFalse(userRepository.existsByEmail("other@example.com"));
    }

    private User buildUser(String username, String email) {
        return User.builder()
                .username(username)
                .email(email)
                .password("hashed-password")
                .role(Role.USER)
                .build();
    }
}
