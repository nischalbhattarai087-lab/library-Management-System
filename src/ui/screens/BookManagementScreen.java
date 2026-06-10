package ui.screens;

import model.Book;
import storage.StorageManager;
import ui.components.*;
import ui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Book Management screen with Add/Update/Delete/Search functionality.
 * Real-time search, form validation, and a styled JTable of books.
 */
public class BookManagementScreen extends JPanel {

    private StorageManager storage;
    private Runnable onDataChanged;

    // Form fields
    private ModernTextField idField, titleField, authorField, isbnField, genreField, qtyField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;

    // Table
    private DefaultTableModel tableModel;
    private ModernTable table;
    private ModernTextField searchField;

    private String selectedBookId = null;

    private static final String[] COLUMNS = {"ID", "Title", "Author", "ISBN", "Genre", "Total Qty", "Available"};

    public BookManagementScreen(StorageManager storage, Runnable onDataChanged) {
        this.storage = storage;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_BASE);
        buildUI();
        refreshTable(null);
    }

    private void buildUI() {
        // Left panel: form
        JPanel formPanel = buildFormPanel();
        // Right panel: table
        JPanel tablePanel = buildTablePanel();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, tablePanel);
        split.setDividerLocation(320);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(Theme.BORDER);
        split.setOpaque(true);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG_MANTLE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Book Management");
        header.setFont(Theme.FONT_HEADING);
        header.setForeground(Theme.TEXT_PRIMARY);
        header.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Add or manage library books");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_SECONDARY);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        idField     = makeField("Book ID (auto-generated)");
        idField.setEnabled(false);
        idField.setForeground(Theme.TEXT_DISABLED);
        titleField  = makeField("Book Title *");
        authorField = makeField("Author Name *");
        isbnField   = makeField("ISBN Code *");
        genreField  = makeField("Genre / Category");
        qtyField    = makeField("Quantity *");

        addBtn    = new ModernButton("Add Book");
        updateBtn = new ModernButton("Update", ModernButton.Variant.SECONDARY);
        deleteBtn = new ModernButton("Delete", ModernButton.Variant.DANGER);
        clearBtn  = new ModernButton("Clear", ModernButton.Variant.GHOST);

        addBtn.setAlignmentX(LEFT_ALIGNMENT);
        updateBtn.setAlignmentX(LEFT_ALIGNMENT);
        deleteBtn.setAlignmentX(LEFT_ALIGNMENT);
        clearBtn.setAlignmentX(LEFT_ALIGNMENT);

        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        JPanel btnRow1 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow1.setOpaque(false);
        btnRow1.add(addBtn);
        btnRow1.add(updateBtn);
        btnRow1.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BUTTON_HEIGHT));
        btnRow1.setAlignmentX(LEFT_ALIGNMENT);

        JPanel btnRow2 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow2.setOpaque(false);
        btnRow2.add(deleteBtn);
        btnRow2.add(clearBtn);
        btnRow2.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BUTTON_HEIGHT));
        btnRow2.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(header);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(24));
        panel.add(makeFormLabel("Book ID"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(idField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFormLabel("Title"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(titleField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFormLabel("Author"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(authorField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFormLabel("ISBN"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(isbnField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFormLabel("Genre"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(genreField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeFormLabel("Quantity"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(qtyField);
        panel.add(Box.createVerticalStrut(24));
        panel.add(btnRow1);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnRow2);

        wireFormActions();
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 24));

        // Search bar
        searchField = new ModernTextField("Search books by title, author, ISBN...");
        searchField.setPreferredSize(new Dimension(0, Theme.INPUT_HEIGHT));

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
        });

        // Table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new ModernTable(tableModel);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromSelection();
        });

        ModernScrollPane scrollPane = new ModernScrollPane(table);

        JLabel tableTitle = new JLabel("All Books");
        tableTitle.setFont(Theme.FONT_SUBHEAD);
        tableTitle.setForeground(Theme.TEXT_PRIMARY);

        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(searchField, BorderLayout.BEFORE_FIRST_LINE);
        // Re-layout
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(tableTitle, BorderLayout.NORTH);
        top.add(searchField, BorderLayout.CENTER);

        panel.removeAll();
        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void wireFormActions() {
        addBtn.addActionListener(e -> {
            if (!validateForm(true)) return;
            Book book = new Book();
            book.setTitle(titleField.getText().trim());
            book.setAuthor(authorField.getText().trim());
            book.setIsbn(isbnField.getText().trim());
            book.setGenre(genreField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            book.setQuantity(qty);
            book.setAvailableQuantity(qty);

            if (!storage.addBook(book)) {
                showError("A book with this ISBN already exists.");
                isbnField.setErrored(true);
                return;
            }
            showSuccess("Book added successfully!");
            clearForm();
            refreshTable(null);
            onDataChanged.run();
        });

        updateBtn.addActionListener(e -> {
            if (selectedBookId == null) return;
            if (!validateForm(false)) return;
            storage.findBookByIsbn(isbnField.getText().trim()).ifPresent(existing -> {
                if (!existing.getId().equals(selectedBookId)) {
                    showError("ISBN already used by another book.");
                    isbnField.setErrored(true);
                    return;
                }
            });
            Book book = new Book(selectedBookId, titleField.getText().trim(), authorField.getText().trim(),
                    isbnField.getText().trim(), genreField.getText().trim(),
                    Integer.parseInt(qtyField.getText().trim()),
                    storage.findBookByIsbn(isbnField.getText().trim())
                            .map(b -> Math.min(b.getAvailableQuantity(), Integer.parseInt(qtyField.getText().trim())))
                            .orElse(Integer.parseInt(qtyField.getText().trim())));
            storage.updateBook(book);
            showSuccess("Book updated!");
            clearForm();
            refreshTable(null);
            onDataChanged.run();
        });

        deleteBtn.addActionListener(e -> {
            if (selectedBookId == null) return;
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete book: " + titleField.getText() + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                storage.deleteBook(selectedBookId);
                showSuccess("Book deleted.");
                clearForm();
                refreshTable(null);
                onDataChanged.run();
            }
        });

        clearBtn.addActionListener(e -> clearForm());
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) { clearForm(); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        storage.getAllBooks().stream()
                .filter(b -> b.getId().equals(id))
                .findFirst().ifPresent(book -> {
                    selectedBookId = book.getId();
                    idField.setText(book.getId());
                    titleField.setText(book.getTitle());
                    authorField.setText(book.getAuthor());
                    isbnField.setText(book.getIsbn());
                    genreField.setText(book.getGenre());
                    qtyField.setText(String.valueOf(book.getQuantity()));
                    updateBtn.setEnabled(true);
                    deleteBtn.setEnabled(true);
                    addBtn.setEnabled(false);
                });
    }

    private void clearForm() {
        selectedBookId = null;
        idField.setText(""); titleField.setText(""); authorField.setText("");
        isbnField.setText(""); genreField.setText(""); qtyField.setText("");
        titleField.setErrored(false); authorField.setErrored(false);
        isbnField.setErrored(false); qtyField.setErrored(false);
        updateBtn.setEnabled(false); deleteBtn.setEnabled(false);
        addBtn.setEnabled(true);
        table.clearSelection();
    }

    private boolean validateForm(boolean checkIsbn) {
        boolean ok = true;
        if (titleField.getText().isBlank()) { titleField.setErrored(true); ok = false; }
        if (authorField.getText().isBlank()) { authorField.setErrored(true); ok = false; }
        if (isbnField.getText().isBlank()) { isbnField.setErrored(true); ok = false; }
        try { Integer.parseInt(qtyField.getText().trim()); }
        catch (Exception ex) { qtyField.setErrored(true); ok = false; }
        if (!ok) showError("Please fill in all required fields correctly.");
        return ok;
    }

    private void doSearch() {
        refreshTable(searchField.getText().trim());
    }

    public void refreshTable(String query) {
        tableModel.setRowCount(0);
        List<Book> books = query == null || query.isBlank()
                ? storage.getAllBooks()
                : storage.searchBooks(query);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(),
                    b.getIsbn(), b.getGenre(), b.getQuantity(), b.getAvailableQuantity()
            });
        }
    }

    private ModernTextField makeField(String placeholder) {
        ModernTextField f = new ModernTextField(placeholder);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.INPUT_HEIGHT));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JLabel makeFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_LABEL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
