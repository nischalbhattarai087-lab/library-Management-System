package model;

public class Student {
    private String id;
    private String name;
    private String email;
    private String department;
    private String phone;

    public Student() {}

    public Student(String id, String name, String email, String department, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.phone = phone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String toCsv() {
        return escapeCsv(id) + "," + escapeCsv(name) + "," + escapeCsv(email) + ","
                + escapeCsv(department) + "," + escapeCsv(phone);
    }

    public static Student fromCsv(String line) {
        String[] parts = parseCsvLine(line);
        if (parts.length < 5) return null;
        Student s = new Student();
        s.id = parts[0];
        s.name = parts[1];
        s.email = parts[2];
        s.department = parts[3];
        s.phone = parts[4];
        return s;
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
        return name + " [" + id + "]";
    }
}
