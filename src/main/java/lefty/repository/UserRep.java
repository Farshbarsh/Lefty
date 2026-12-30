package lefty.repository;

import lefty.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class UserRep {
    private static final Path FILE_PATH = Path.of("data", "users.csv");
    private ArrayList<User> users = new ArrayList<>();

    public UserRep() {
        loadAll();
    }

    public void save(User user) {
        users.add(user);
        saveAll();
    }

    public boolean existsByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public boolean existsByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
    public User findByUsernameOrEmail(String input) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(input)) {
                return user;
            }
        }
        return null;
    }


    private void loadAll() {
        if (!Files.exists(FILE_PATH)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(FILE_PATH)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 5) {
                    User user = new User(parts[0], parts[1], parts[2], parts[3], parts[4]);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.out.println("Fehler beim Laden der Benutzerdatei: " + e.getMessage());
        }
    }

    private void saveAll() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(FILE_PATH)) {
                for (User user : users) {
                    String line = user.getFirstName() + ";"
                            + user.getLastName() + ";"
                            + user.getUsername() + ";"
                            + user.getEmail() + ";"
                            + user.getPassword();
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Fehler beim Speichern der Benutzerdatei: " + e.getMessage());
        }
    }
}
