package lefty.repository;

import lefty.model.Item;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class ItemRep {
    private static final Path FILE_PATH = Path.of("data", "items.csv");
    private ArrayList<Item> items = new ArrayList<>();

    public ItemRep() {
        loadAll();
    }

    public void save(Item item) {
        items.add(item);
        saveAll();
    }

    public void delete(Item item) {
        items.remove(item);
        saveAll();
    }

    public ArrayList<Item> getAll() {
        return items;
    }

    public ArrayList<Item> getByOwner(String username) {
        ArrayList<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (item.getOwnerUsername().equalsIgnoreCase(username)) {
                result.add(item);
            }
        }
        return result;
    }

    private void loadAll() {
        if (!Files.exists(FILE_PATH)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(FILE_PATH)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 7) {
                    double price = Double.parseDouble(parts[3]);
                    items.add(new Item(parts[0], parts[1], parts[2], price,
                            parts[4], parts[5], parts[6], ""));
                } else if (parts.length >= 8) {
                    double price = Double.parseDouble(parts[3]);
                    items.add(new Item(parts[0], parts[1], parts[2], price,
                            parts[4], parts[5], parts[6], parts[7]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Fehler beim Laden der Inserate: " + e.getMessage());
        }
    }

    private void saveAll() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(FILE_PATH)) {
                for (Item item : items) {
                    String line = item.getId() + ";"
                            + item.getTitle() + ";"
                            + item.getCategory() + ";"
                            + item.getPricePerDay() + ";"
                            + item.getLocation() + ";"
                            + item.getDescription().replace("\n", " ") + ";"
                            + item.getOwnerUsername() + ";"
                            + item.getImagePath();
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Fehler beim Speichern der Inserate: " + e.getMessage());
        }
    }
}
