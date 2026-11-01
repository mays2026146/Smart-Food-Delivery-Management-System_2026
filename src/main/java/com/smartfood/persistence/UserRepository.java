package com.smartfood.persistence;

import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** User repository. No-arg constructor is isolated for tests; Path constructor persists users. */
public class UserRepository {
    private final List<User> users = new ArrayList<>();
    private final Path storageFile;

    public UserRepository() {
        storageFile = null;
        seedDefaults();
    }

    public UserRepository(Path storageFile) {
        if (storageFile == null) throw new IllegalArgumentException("Storage file is required.");
        this.storageFile = storageFile;
        if (Files.exists(storageFile)) load();
        else { seedDefaults(); persist(); }
        if (users.isEmpty()) { seedDefaults(); persist(); }
    }

    private void seedDefaults() {
        users.clear();
        users.add(new User(1, "customer", "1234", UserRole.CUSTOMER));
        users.add(new User(2, "manager", "1234", UserRole.MANAGER));
    }

    public Optional<User> findByUsername(String username) {
        return users.stream().filter(user -> user.getUsername().equals(username)).findFirst();
    }

    /** Returns a defensive copy of all registered users. */
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    private void load() {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(storageFile))) {
            Object data = in.readObject();
            if (!(data instanceof List<?> list)) throw new IOException("Invalid users file format.");
            for (Object item : list) {
                if (!(item instanceof User)) throw new IOException("Invalid user record.");
                users.add((User) item);
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("Could not load users from " + storageFile.toAbsolutePath(), ex);
        }
    }

    private void persist() {
        if (storageFile == null) return;
        try {
            Path absolute = storageFile.toAbsolutePath();
            if (absolute.getParent() != null) Files.createDirectories(absolute.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(absolute))) {
                out.writeObject(new ArrayList<>(users));
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save users to " + storageFile.toAbsolutePath(), ex);
        }
    }
}
