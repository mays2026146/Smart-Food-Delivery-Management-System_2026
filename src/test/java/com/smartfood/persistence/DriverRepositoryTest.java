
package com.smartfood.persistence;

import com.smartfood.domain.Driver;
import com.smartfood.domain.DriverType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DriverRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void findAllSeedsDriversWhenFileDoesNotExist() {
        Path file = tempDir.resolve("drivers.dat");
        DriverRepository repository = new DriverRepository(file);

        List<Driver> drivers = repository.findAll();

        assertEquals(4, drivers.size());
        assertTrue(Files.exists(file));
    }

    @Test
    void saveAllAndFindAllPersistDrivers() {
        Path file = tempDir.resolve("drivers.dat");
        DriverRepository repository = new DriverRepository(file);

        List<Driver> drivers = List.of(
            new Driver("D10", "Test Driver",
                DriverType.BICYCLE, 1.0, 10)
        );

        repository.saveAll(drivers);
        List<Driver> loaded = repository.findAll();

        assertEquals(1, loaded.size());
        assertEquals("D10", loaded.get(0).getId());
    }

    @Test
    void addNewDriverSuccessfully() {
        DriverRepository repository =
            new DriverRepository(tempDir.resolve("drivers.dat"));

        repository.saveAll(new ArrayList<>());

        Driver driver = new Driver("D20", "New Driver",
            DriverType.CAR, 2.0, 15);

        repository.add(driver);

        List<Driver> loaded = repository.findAll();
        assertEquals(1, loaded.size());
        assertEquals("D20", loaded.get(0).getId());
    }

    @Test
    void addDuplicateDriverIdIgnoringCaseThrowsException() {
        DriverRepository repository =
            new DriverRepository(tempDir.resolve("drivers.dat"));

        repository.saveAll(List.of(
            new Driver("D20", "First Driver",
                DriverType.CAR, 2.0, 15)
        ));

        Driver duplicate = new Driver("d20", "Duplicate Driver",
            DriverType.BICYCLE, 1.0, 10);

        assertThrows(IllegalArgumentException.class,
            () -> repository.add(duplicate));
    }

    @Test
    void findAllSeedsDriversWhenFileContainsInvalidData()
            throws IOException {
        Path file = tempDir.resolve("invalid.dat");

        try (ObjectOutputStream out =
                 new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("not a driver list");
        }

        DriverRepository repository = new DriverRepository(file);

        List<Driver> drivers = repository.findAll();

        assertEquals(4, drivers.size());
        assertTrue(Files.exists(file));
    }

    @Test
    void constructorRejectsNullPath() {
        assertThrows(NullPointerException.class,
            () -> new DriverRepository(null));
    }
}
