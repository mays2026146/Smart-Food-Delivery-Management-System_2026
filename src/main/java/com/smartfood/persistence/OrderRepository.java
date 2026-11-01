
package com.smartfood.persistence;

import com.smartfood.domain.Order;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository for orders.
 * Supports in-memory storage for tests and file-backed storage
 * for the application, with automatic reload before each operation.
 */
public class OrderRepository {

    private final List<Order> orders = new ArrayList<>();
    private final Path storageFile;
    private int nextId = 1;

    /** Creates an in-memory repository (useful for isolated unit tests). */
    public OrderRepository() {
        this.storageFile = null;
    }

    /** Creates a file-backed repository. */
    public OrderRepository(Path storageFile) {
        if (storageFile == null) {
            throw new IllegalArgumentException("Storage file is required.");
        }

        this.storageFile = storageFile;
        loadFromDisk();
    }

    /** Saves or updates an order. */
    public synchronized Order save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order is required.");
        }

        loadFromDisk();

        int existingIndex = -1;

        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId() == order.getId()) {
                existingIndex = i;
                break;
            }
        }

        if (existingIndex >= 0) {
            orders.set(existingIndex, order);
        } else {
            orders.add(order);
        }

        nextId = Math.max(nextId, order.getId() + 1);

        persistToDisk();

        return order;
    }

    /** Generates the next order ID. */
    public synchronized int nextId() {
        loadFromDisk();
        return nextId++;
    }

    /** Finds an order by ID. */
    public synchronized Optional<Order> findById(int id) {
        loadFromDisk();

        return orders.stream()
                .filter(order -> order.getId() == id)
                .findFirst();
    }

    /** Returns all orders. */
    public synchronized List<Order> findAll() {
        loadFromDisk();
        return new ArrayList<>(orders);
    }

    /** Reloads orders from disk and updates the next ID. */
    @SuppressWarnings("unchecked")
    private void loadFromDisk() {

        // In-memory repository: no disk reload needed.
        if (storageFile == null) {
            return;
        }

        if (!Files.exists(storageFile)) {
            orders.clear();
            nextId = 1;
            return;
        }

        try {
            Path parent = storageFile.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectInputStream input =
                         new ObjectInputStream(Files.newInputStream(storageFile))) {

                Object saved = input.readObject();

                if (!(saved instanceof List<?>)) {
                    throw new IOException(
                            "Saved orders file has an unexpected format."
                    );
                }

                orders.clear();
                orders.addAll((List<Order>) saved);

                nextId = orders.stream()
                        .mapToInt(Order::getId)
                        .max()
                        .orElse(0) + 1;
            }

        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            throw new IllegalStateException(
                    "Could not load saved orders from "
                            + storageFile.toAbsolutePath(),
                    ex
            );
        }
    }

    /** Persists orders to disk. */
    private void persistToDisk() {

        if (storageFile == null) {
            return;
        }

        try {
            Path absoluteFile = storageFile.toAbsolutePath();
            Path parent = absoluteFile.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream output =
                         new ObjectOutputStream(Files.newOutputStream(absoluteFile))) {

                output.writeObject(new ArrayList<>(orders));
            }

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Could not save orders to "
                            + storageFile.toAbsolutePath(),
                    ex
            );
        }
    }
}
