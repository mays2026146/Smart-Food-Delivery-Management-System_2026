package com.smartfood.persistence;

import com.smartfood.domain.Driver;
import com.smartfood.domain.DriverType;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Persistent storage for delivery drivers and their live availability status. */
public class DriverRepository {
    private final Path file;
    public DriverRepository() { this(Path.of("data", "drivers.dat")); }
    public DriverRepository(Path file) { this.file = Objects.requireNonNull(file); }

    @SuppressWarnings("unchecked")
    public synchronized List<Driver> findAll() {
        try {
            if (Files.exists(file)) {
                try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
                    Object value = in.readObject();
                    if (value instanceof List<?>) return new ArrayList<>((List<Driver>) value);
                }
            }
        } catch (Exception ex) {
            System.err.println("Could not read drivers file: " + ex.getMessage());
        }
        List<Driver> seeded = new ArrayList<>();
        seeded.add(new Driver("D01", "أحمد", DriverType.BICYCLE, 1.2, 18));
        seeded.add(new Driver("D02", "سامي", DriverType.MOTORCYCLE, 3.5, 12));
        seeded.add(new Driver("D03", "ليث", DriverType.CAR, 2.4, 15));
        seeded.add(new Driver("D04", "نور", DriverType.ELECTRIC_VEHICLE, 1.8, 10));
        saveAll(seeded);
        return seeded;
    }

    public synchronized void saveAll(List<Driver> drivers) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(new ArrayList<>(drivers));
            }
            try { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException ex) { Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException ex) { throw new IllegalStateException("تعذر حفظ بيانات السائقين: " + ex.getMessage(), ex); }
    }

    public synchronized void add(Driver driver) {
        List<Driver> all = findAll();
        if (all.stream().anyMatch(d -> d.getId().equalsIgnoreCase(driver.getId())))
            throw new IllegalArgumentException("رقم السائق موجود مسبقاً");
        all.add(driver); saveAll(all);
    }
}
