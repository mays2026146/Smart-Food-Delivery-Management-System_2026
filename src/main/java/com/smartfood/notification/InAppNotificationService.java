package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import com.smartfood.persistence.UserRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Persistent in-app notifications addressed to a specific customer username. */
public class InAppNotificationService {
    private static final Path DEFAULT_FILE = Path.of("data", "customer-notifications.tsv");
    private final Path file;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public InAppNotificationService() { this(DEFAULT_FILE); }

    /** Allows isolated storage paths for tests while the application uses data/customer-notifications.tsv. */
    public InAppNotificationService(Path file) {
        if (file == null) throw new IllegalArgumentException("Notification file is required");
        this.file = file;
    }

    public static final class Entry {
        private final String id;
        private final String username;
        private final String title;
        private final String message;
        private final String timestamp;
        private final int orderId;
        private boolean read;

        private Entry(String id, String username, String title, String message, String timestamp, int orderId, boolean read) {
            this.id=id; this.username=username; this.title=title; this.message=message; this.timestamp=timestamp; this.orderId=orderId; this.read=read;
        }
        public String getId(){return id;} public String getUsername(){return username;} public String getTitle(){return title;}
        public String getMessage(){return message;} public String getTimestamp(){return timestamp;} public int getOrderId(){return orderId;} public boolean isRead(){return read;}
    }

    public void notifyCustomer(User customer, String title, String message) {
        if (customer == null || customer.getRole() != UserRole.CUSTOMER) return;
        append(new Entry(UUID.randomUUID().toString(), customer.getUsername(), safe(title), safe(message), LocalDateTime.now().format(FORMAT), 0, false));
    }

    public void notifyOrderCustomer(Order order, String title, String message) {
        if (order == null) return;
        append(new Entry(UUID.randomUUID().toString(), order.getCustomer().getUsername(), safe(title), safe(message), LocalDateTime.now().format(FORMAT), order.getId(), false));
    }

    /** Sends a manager announcement to every customer account currently in users.dat. */
    public void notifyAllCustomers(String title, String message) {
        List<User> users = new UserRepository(Path.of("data", "users.dat")).findAll();
        for (User user : users) if (user.getRole() == UserRole.CUSTOMER) notifyCustomer(user, title, message);
    }

    public List<Entry> getForCustomer(String username) {
        List<Entry> result = new ArrayList<>();
        for (Entry entry : readAll()) if (entry.username.equalsIgnoreCase(username)) result.add(entry);
        result.sort(Comparator.comparing(Entry::getTimestamp).reversed());
        return result;
    }

    public int unreadCount(String username) {
        int count=0;
        for (Entry entry : readAll()) if (entry.username.equalsIgnoreCase(username) && !entry.read) count++;
        return count;
    }

    public void markAllRead(String username) {
        List<Entry> entries=readAll();
        for (Entry entry : entries) if (entry.username.equalsIgnoreCase(username)) entry.read=true;
        writeAll(entries);
    }

    private synchronized void append(Entry entry) {
        List<Entry> entries=readAll(); entries.add(entry); writeAll(entries);
    }

    private synchronized List<Entry> readAll() {
        List<Entry> entries=new ArrayList<>();
        if (!Files.exists(file)) return entries;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p=line.split("\\t", -1);
                if (p.length != 7) continue;
                try { entries.add(new Entry(p[0], decode(p[1]), decode(p[2]), decode(p[3]), p[4], Integer.parseInt(p[5]), Boolean.parseBoolean(p[6]))); }
                catch (RuntimeException ignored) { /* Skip malformed records, preserve valid notifications. */ }
            }
        } catch (IOException ex) { throw new IllegalStateException("تعذر قراءة إشعارات العملاء", ex); }
        return entries;
    }

    private synchronized void writeAll(List<Entry> entries) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            List<String> lines=new ArrayList<>();
            for (Entry e : entries) lines.add(e.id+"\t"+encode(e.username)+"\t"+encode(e.title)+"\t"+encode(e.message)+"\t"+e.timestamp+"\t"+e.orderId+"\t"+e.read);
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) { throw new IllegalStateException("تعذر حفظ إشعارات العملاء", ex); }
    }

    private static String encode(String value) { return Base64.getEncoder().encodeToString(safe(value).getBytes(StandardCharsets.UTF_8)); }
    private static String decode(String value) { return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8); }
    private static String safe(String value) { return value == null ? "" : value.replace('\n', ' ').replace('\r', ' '); }
}
