package lefty.model;

public class Item {
    private String id;
    private String title;
    private String category;
    private double pricePerDay;
    private String location;
    private String description;
    private String ownerUsername;
    private String imagePath;

    public Item(String id, String title, String category, double pricePerDay,
                String location, String description, String ownerUsername, String imagePath) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.pricePerDay = pricePerDay;
        this.location = location;
        this.description = description;
        this.ownerUsername = ownerUsername;
        this.imagePath = imagePath == null ? "" : imagePath;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getPricePerDay() { return pricePerDay; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getOwnerUsername() { return ownerUsername; }
    public String getImagePath() { return imagePath; }
}
