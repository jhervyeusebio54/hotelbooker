package com.hotelbooker.util;

import com.hotelbooker.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * UserManager with file persistence and password hashing (SHA-256).
 * Stores users in users.txt as: fullName|username|hashedPassword|role
 */
public class UserManager {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";
    private static final String LEGACY_USERS_FILE = "users.txt";
    private static List<User> users = new ArrayList<>();
    private static User currentUser;
    private static Preferences prefs = Preferences.userNodeForPackage(UserManager.class);

    static {
        // ensure data directory exists
        try {
            File d = new File(DATA_DIR);
            if (!d.exists()) d.mkdirs();
            // migrate legacy users.txt if present
            File legacy = new File(LEGACY_USERS_FILE);
            File target = new File(USERS_FILE);
            if (legacy.exists() && !target.exists()) {
                legacy.renameTo(target);
            }
            // load from file if present; otherwise create defaults
            try {
                loadUsers();
            } catch (IOException e) {
                // create default users
                users.add(new User("Administrator", "admin", hash("password"), "admin"));
                users.add(new User("Guest User", "guest", hash("guestpass"), "guest"));
                try {
                    saveUsers();
                } catch (IOException ex) {
                    // ignore
                }
            }
        } catch (Exception ex) {
            // fallback to defaults if directory creation fails
            users.add(new User("Administrator", "admin", hash("password"), "admin"));
            users.add(new User("Guest User", "guest", hash("guestpass"), "guest"));
        }
    }

    private static void loadUsers() throws IOException {
        users.clear();
        File f = new File(USERS_FILE);
        if (!f.exists()) return; // no users file yet
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 4) continue;
                users.add(new User(parts[0], parts[1], parts[2], parts[3]));
            }
        }
    }

    private static void saveUsers() throws IOException {
        File f = new File(USERS_FILE);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(f))) {
            for (User u : users) {
                w.write(String.join("|", u.getFullName(), u.getUsername(), u.getPassword(), u.getRole()));
                w.newLine();
            }
        }
    }

    public static User login(String username, String plainPassword) {
        String hashed = hash(plainPassword);
        System.out.println("[LOGIN] Trying username='" + username + "' hashed='" + hashed + "'");
        System.out.println("[LOGIN] Loaded " + users.size() + " users:");
        for (User u : users) {
            System.out.println("  -> username='" + u.getUsername() + "' storedHash='" + u.getPassword() + "' role='" + u.getRole() + "'");
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(hashed)) {
                currentUser = u;
                System.out.println("[LOGIN] Success: " + u.getUsername());
                return u;
            }
        }
        System.out.println("[LOGIN] Failed - no match found");
        return null;
    }

    public static boolean register(User newUserPlain) {
        // check duplicates
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(newUserPlain.getUsername())) {
                return false;
            }
        }
        // store hashed password
        User stored = new User(newUserPlain.getFullName(), newUserPlain.getUsername(), hash(newUserPlain.getPassword()), newUserPlain.getRole());
        users.add(stored);
        currentUser = stored;
        try {
            saveUsers();
        } catch (IOException e) {
            System.err.println("Failed saving users: " + e.getMessage());
        }
        return true;
    }

    /**
     * Convenience register method matching older expected signature.
     */
    public static boolean register(String fullName, String email, String password, String role) {
        User u = new User(fullName, email, password, role);
        return register(u);
    }

    public static boolean resetPassword(String username, String newPlain) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                try {
                    users.remove(u);
                    users.add(new User(u.getFullName(), u.getUsername(), hash(newPlain), u.getRole()));
                    saveUsers();
                    return true;
                } catch (IOException e) {
                    return false;
                }
            }
        }
        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static List<User> getAllUsers() {
        return users;
    }

    public static String getRememberedEmail() {
        return prefs.get("rememberedEmail", "");
    }

    public static void setRememberedEmail(String email) {
        if (email == null || email.isEmpty()) prefs.remove("rememberedEmail");
        else prefs.put("rememberedEmail", email);
    }

    private static String hash(String input) {
        if (input == null) input = "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}