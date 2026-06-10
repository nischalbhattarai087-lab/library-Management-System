package model;

public class Transaction {
    public static final String STATUS_ISSUED = "ISSUED";
    public static final String STATUS_RETURNED = "RETURNED";

    private String id;
    private String studentId;
    private String studentName;
    private String bookIsbn;
    private String bookTitle;
    private String issueDate;
    private String dueDate;
    private String returnDate;
    private String status;

    public Transaction() {}

    public Transaction(String id, String studentId, String studentName, String bookIsbn,
                       String bookTitle, String issueDate, String dueDate, String returnDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.bookIsbn = bookIsbn;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isOverdue() {
        if (!STATUS_ISSUED.equals(status)) return false;
        try {
            java.time.LocalDate due = java.time.LocalDate.parse(dueDate);
            return java.time.LocalDate.now().isAfter(due);
        } catch (Exception e) {
            return false;
        }
    }

    public String toCsv() {
        return escapeCsv(id) + "," + escapeCsv(studentId) + "," + escapeCsv(studentName) + ","
                + escapeCsv(bookIsbn) + "," + escapeCsv(bookTitle) + "," + escapeCsv(issueDate) + ","
                + escapeCsv(dueDate) + "," + escapeCsv(returnDate != null ? returnDate : "") + ","
                + escapeCsv(status);
    }

    public static Transaction fromCsv(String line) {
        String[] parts = parseCsvLine(line);
        if (parts.length < 9) return null;
        Transaction t = new Transaction();
        t.id = parts[0];
        t.studentId = parts[1];
        t.studentName = parts[2];
        t.bookIsbn = parts[3];
        t.bookTitle = parts[4];
        t.issueDate = parts[5];
        t.dueDate = parts[6];
        t.returnDate = parts[7];
        t.status = parts[8];
        return t;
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
}
