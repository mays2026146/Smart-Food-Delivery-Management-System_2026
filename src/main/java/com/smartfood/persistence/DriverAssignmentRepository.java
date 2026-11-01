package com.smartfood.persistence;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Stores active order-to-driver assignments as a small human-readable properties file. */
public class DriverAssignmentRepository {
    private final Path file;
    public DriverAssignmentRepository() { this(Path.of("data", "driver-assignments.properties")); }
    public DriverAssignmentRepository(Path file) { this.file = Objects.requireNonNull(file); }
    private Properties read() {
        Properties p = new Properties();
        if (Files.exists(file)) try (var in = Files.newInputStream(file)) { p.load(in); }
        catch (IOException ex) { throw new IllegalStateException("تعذر قراءة إسنادات الطلبات", ex); }
        return p;
    }
    private void write(Properties p) {
        try { Path parent=file.toAbsolutePath().getParent(); if(parent!=null) Files.createDirectories(parent);
            try(var out=Files.newOutputStream(file)){p.store(out,"Active Smart Food driver assignments");}
        } catch(IOException ex){throw new IllegalStateException("تعذر حفظ إسناد الطلب",ex);}
    }
    public synchronized Optional<String> findDriverId(int orderId) { return Optional.ofNullable(read().getProperty(String.valueOf(orderId))); }
    public synchronized void assign(int orderId, String driverId) { Properties p=read(); p.setProperty(String.valueOf(orderId),driverId); write(p); }
    public synchronized void remove(int orderId) { Properties p=read(); p.remove(String.valueOf(orderId)); write(p); }
    public synchronized boolean isAssigned(int orderId) { return findDriverId(orderId).isPresent(); }
    public synchronized boolean isDriverAssigned(String driverId) { Properties p = read(); return p.stringPropertyNames().stream().anyMatch(orderId -> Objects.equals(p.getProperty(orderId), driverId)); }
}
