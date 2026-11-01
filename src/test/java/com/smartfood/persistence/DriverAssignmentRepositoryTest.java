
package com.smartfood.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DriverAssignmentRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileHasNoAssignments() {
        DriverAssignmentRepository repository =
            new DriverAssignmentRepository(
                tempDir.resolve("assignments.properties"));

        assertEquals(Optional.empty(), repository.findDriverId(1));
        assertFalse(repository.isAssigned(1));
        assertFalse(repository.isDriverAssigned("D01"));
    }

    @Test
    void assignAndFindDriver() {
        DriverAssignmentRepository repository =
            new DriverAssignmentRepository(
                tempDir.resolve("assignments.properties"));

        repository.assign(101, "D01");

        assertEquals(Optional.of("D01"),
            repository.findDriverId(101));
        assertTrue(repository.isAssigned(101));
        assertTrue(repository.isDriverAssigned("D01"));
    }

    @Test
    void reassignOrderUpdatesDriver() {
        DriverAssignmentRepository repository =
            new DriverAssignmentRepository(
                tempDir.resolve("assignments.properties"));

        repository.assign(101, "D01");
        repository.assign(101, "D02");

        assertEquals(Optional.of("D02"),
            repository.findDriverId(101));
        assertFalse(repository.isDriverAssigned("D01"));
        assertTrue(repository.isDriverAssigned("D02"));
    }

    @Test
    void removeAssignment() {
        DriverAssignmentRepository repository =
            new DriverAssignmentRepository(
                tempDir.resolve("assignments.properties"));

        repository.assign(101, "D01");
        repository.remove(101);

        assertEquals(Optional.empty(), repository.findDriverId(101));
        assertFalse(repository.isAssigned(101));
        assertFalse(repository.isDriverAssigned("D01"));
    }

    @Test
    void assignmentsPersistWhenRepositoryIsRecreated() {
        Path file = tempDir.resolve("assignments.properties");

        DriverAssignmentRepository first =
            new DriverAssignmentRepository(file);
        first.assign(202, "D03");

        DriverAssignmentRepository second =
            new DriverAssignmentRepository(file);

        assertEquals(Optional.of("D03"),
            second.findDriverId(202));
        assertTrue(Files.exists(file));
    }

    @Test
    void removingUnknownOrderDoesNotFail() {
        DriverAssignmentRepository repository =
            new DriverAssignmentRepository(
                tempDir.resolve("assignments.properties"));

        assertDoesNotThrow(() -> repository.remove(999));
        assertFalse(repository.isAssigned(999));
    }

    @Test
    void constructorRejectsNullPath() {
        assertThrows(NullPointerException.class,
            () -> new DriverAssignmentRepository(null));
    }
}
