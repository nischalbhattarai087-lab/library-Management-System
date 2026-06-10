package storage;

import model.Book;
import model.Student;
import model.Transaction;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all data persistence using CSV files.
 * Maintains in-memory lists for fast access and auto-saves on every mutation.
 */
public class StorageManager {
    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + "/books.csv";
    private static final String STUDENTS_FILE = DATA_DIR + "/students.csv";
    private static final String TRANSACTIONS_FILE = DATA_DIR + "/transactions.csv";

    private List<Book> books = new ArrayList<>();
    private List<Student> students = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    private static StorageManager instance;

    public static StorageManager getInstance() {
        if (instance == null) instance = new StorageManager();
        return instance;
    }

    private StorageManager() {
        initDataDirectory();
        loadAll();
    }

    private void initDataDirectory() {
        new File(DATA_DIR).mkdirs();
    }

    private void loadAll() {
        books = loadBooks();
        students = loadStudents();
        transactions = loadTransactions();
    }

    // ─── BOOK OPERATIONS ────────────────────────────────────────────────────────

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) return getAllBooks();
        String q = query.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q)
                        || b.getAuthor().toLowerCase().contains(q)
                        || b.getIsbn().toLowerCase().contains(q)
                        || b.getGenre().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    public boolean addBook(Book book) {
        if (findBookByIsbn(book.getIsbn()).isPresent()) return false;
        book.setId(generateId("BK"));
        books.add(book);
        saveBooks();
        return true;
    }

    public boolean updateBook(Book updated) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(updated.getId())) {
                books.set(i, updated);
                saveBooks();
                return true;
            }
        }
        return false;
    }

    public boolean deleteBook(String bookId) {
        boolean removed = books.removeIf(b -> b.getId().equals(bookId));
        if (removed) saveBooks();
        return removed;
    }

    // ─── STUDENT OPERATIONS ─────────────────────────────────────────────────────

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<Student> searchStudents(String query) {
        if (query == null || query.isBlank()) return getAllStudents();
        String q = query.toLowerCase();
        return students.stream()
                .filter(s -> s.getName().toLowerCase().contains(q)
                        || s.getId().toLowerCase().contains(q)
                        || s.getDepartment().toLowerCase().contains(q)
                        || s.getEmail().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public Optional<Student> findStudentById(String id) {
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst();
    }

    public boolean addStudent(Student student) {
        if (findStudentById(student.getId()).isPresent()) return false;
        students.add(student);
        saveStudents();
        return true;
    }

    public boolean updateStudent(Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(updated.getId())) {
                students.set(i, updated);
                saveStudents();
                return true;
            }
        }
        return false;
    }

    public boolean deleteStudent(String studentId) {
        boolean removed = students.removeIf(s -> s.getId().equals(studentId));
        if (removed) saveStudents();
        return removed;
    }

    // ─── TRANSACTION / ISSUE-RETURN OPERATIONS ──────────────────────────────────

    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public List<Transaction> getActiveIssues() {
        return transactions.stream()
                .filter(t -> Transaction.STATUS_ISSUED.equals(t.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByStudent(String studentId) {
        return transactions.stream()
                .filter(t -> t.getStudentId().equalsIgnoreCase(studentId))
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByBook(String isbn) {
        return transactions.stream()
                .filter(t -> t.getBookIsbn().equalsIgnoreCase(isbn))
                .collect(Collectors.toList());
    }

    /**
     * Issues a book to a student. Validates both exist and book is available.
     * @return error message string, or null on success
     */
    public String issueBook(String studentId, String isbn, int loanDays) {
        Optional<Student> studentOpt = findStudentById(studentId);
        if (studentOpt.isEmpty()) return "Student ID not found: " + studentId;

        Optional<Book> bookOpt = findBookByIsbn(isbn);
        if (bookOpt.isEmpty()) return "Book ISBN not found: " + isbn;

        Book book = bookOpt.get();
        if (book.getAvailableQuantity() <= 0) return "No copies available for: " + book.getTitle();

        // Check if student already has this book
        boolean alreadyHas = transactions.stream().anyMatch(t ->
                t.getStudentId().equalsIgnoreCase(studentId)
                        && t.getBookIsbn().equalsIgnoreCase(isbn)
                        && Transaction.STATUS_ISSUED.equals(t.getStatus()));
        if (alreadyHas) return "Student already has this book issued.";

        Student student = studentOpt.get();
        String today = LocalDate.now().toString();
        String dueDate = LocalDate.now().plusDays(loanDays).toString();

        Transaction tx = new Transaction(
                generateId("TX"), studentId, student.getName(),
                isbn, book.getTitle(), today, dueDate, "", Transaction.STATUS_ISSUED);
        transactions.add(tx);

        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        saveBooks();
        saveTransactions();
        return null; // success
    }

    /**
     * Returns a book. Finds the active issue transaction.
     * @return error message or null on success
     */
    public String returnBook(String transactionId) {
        for (Transaction tx : transactions) {
            if (tx.getId().equals(transactionId) && Transaction.STATUS_ISSUED.equals(tx.getStatus())) {
                tx.setStatus(Transaction.STATUS_RETURNED);
                tx.setReturnDate(LocalDate.now().toString());

                findBookByIsbn(tx.getBookIsbn()).ifPresent(book -> {
                    book.setAvailableQuantity(book.getAvailableQuantity() + 1);
                    saveBooks();
                });
                saveTransactions();
                return null; // success
            }
        }
        return "Active issue transaction not found for ID: " + transactionId;
    }

    // ─── STATISTICS ─────────────────────────────────────────────────────────────

    public int getTotalBooks() { return books.size(); }
    public int getTotalStudents() { return students.size(); }
    public int getIssuedCount() { return (int) transactions.stream().filter(t -> Transaction.STATUS_ISSUED.equals(t.getStatus())).count(); }
    public int getReturnedCount() { return (int) transactions.stream().filter(t -> Transaction.STATUS_RETURNED.equals(t.getStatus())).count(); }

    // ─── FILE I/O ────────────────────────────────────────────────────────────────

    private List<Book> loadBooks() {
        return loadFromFile(BOOKS_FILE, Book::fromCsv);
    }

    private List<Student> loadStudents() {
        return loadFromFile(STUDENTS_FILE, Student::fromCsv);
    }

    private List<Transaction> loadTransactions() {
        return loadFromFile(TRANSACTIONS_FILE, Transaction::fromCsv);
    }

    private <T> List<T> loadFromFile(String filePath, java.util.function.Function<String, T> parser) {
        List<T> result = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return result;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                T item = parser.apply(line);
                if (item != null) result.add(item);
            }
        } catch (IOException e) {
            System.err.println("Error loading " + filePath + ": " + e.getMessage());
        }
        return result;
    }

    private void saveBooks() {
        saveToFile(BOOKS_FILE, books, Book::toCsv);
    }

    private void saveStudents() {
        saveToFile(STUDENTS_FILE, students, Student::toCsv);
    }

    private void saveTransactions() {
        saveToFile(TRANSACTIONS_FILE, transactions, Transaction::toCsv);
    }

    private <T> void saveToFile(String filePath, List<T> items, java.util.function.Function<T, String> serializer) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (T item : items) {
                writer.write(serializer.apply(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving " + filePath + ": " + e.getMessage());
        }
    }

    private String generateId(String prefix) {
        return prefix + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}
