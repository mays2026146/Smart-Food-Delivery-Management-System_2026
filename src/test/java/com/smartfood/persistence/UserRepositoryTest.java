
package com.smartfood.persistence;

import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void defaultConstructorSeedsUsers() {
        UserRepository repository = new UserRepository();

        assertEquals(2, repository.findAll().size());
        assertTrue(repository.findByUsername("customer").isPresent());
        assertTrue(repository.findByUsername("manager").isPresent());
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        UserRepository repository = new UserRepository();

        assertEquals(Optional.empty(),
            repository.findByUsername("unknown"));
    }

    @Test
    void findByUsernameReturnsCorrectUser() {
        UserRepository repository = new UserRepository();

        User customer = repository.findByUsername("customer")
            .orElseThrow();

        assertEquals("customer", customer.getUsername());
        assertEquals(UserRole.CUSTOMER, customer.getRole());
    }

    @Test
    void findAllReturnsSeparateList() {
        UserRepository repository = new UserRepository();

        List<User> users = repository.findAll();
        users.clear();

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void pathConstructorCreatesAndPersistsUsers() {
        Path file = tempDir.resolve("users.dat");

        UserRepository first = new UserRepository(file);

        assertTrue(Files.exists(file));
        assertEquals(2, first.findAll().size());

        UserRepository second = new UserRepository(file);

        assertEquals(2, second.findAll().size());
        assertTrue(second.findByUsername("customer").isPresent());
        assertTrue(second.findByUsername("manager").isPresent());
    }

    @Test
    void pathConstructorRejectsNullPath() {
        assertThrows(IllegalArgumentException.class,
            () -> new UserRepository((Path) null));
    }

    @Test
    void pathConstructorRejectsInvalidFile() throws Exception {
        Path file = tempDir.resolve("invalid.dat");

        try (ObjectOutputStream out =
                 new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("invalid data");
        }

        assertThrows(IllegalStateException.class,
            () -> new UserRepository(file));
    }

@Test
void pathConstructorSeedsUsersWhenFileContainsEmptyList()
        throws Exception {
    Path file = tempDir.resolve("empty-users.dat");

    try (ObjectOutputStream out =
                 new ObjectOutputStream(Files.newOutputStream(file))) {
        out.writeObject(List.of());
    }

    UserRepository repository = new UserRepository(file);

    assertEquals(2, repository.findAll().size());
    assertTrue(repository.findByUsername("customer").isPresent());
}

@Test
void findByUsernameWithNullReturnsEmpty() {
    UserRepository repository = new UserRepository();

    assertTrue(repository.findByUsername(null).isEmpty());
}

}
