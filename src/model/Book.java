package model;

public class Book {
    private String id;
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private int quantity;
    private int availableQuantity;

    public Book() {}

    public Book(String id, String title, String author, String isbn, String genre, int quantity, int availableQuantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    // CSV serialization: escape commas in fields
    public String toCsv() {
        return escapeCsv(id) + "," + escapeCsv(title) + "," + escapeCsv(author) + ","
                + escapeCsv(isbn) + "," + escapeCsv(genre) + "," + quantity + "," + availableQuantity;
    }

    public static Book fromCsv(String line) {
        String[] parts = parseCsvLine(line);
        if (parts.length < 7) return null;
        try {
            Book b = new Book();
            b.id = parts[0];
            b.title = parts[1];
            b.author = parts[2];
            b.isbn = parts[3];
            b.genre = parts[4];
            b.quantity = Integer.parseInt(parts[5].trim());
            b.availableQuantity = Integer.parseInt(parts[6].trim());
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String[] parseCsvLine(String line) {
        java.util.List<String> result = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }

    @Override
    public String toString() {
        return title + " (" + isbn + ")";
    }
}
