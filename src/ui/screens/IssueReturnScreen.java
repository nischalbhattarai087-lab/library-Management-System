package ui.screens;

import model.Transaction;
import storage.StorageManager;
import ui.components.*;
import ui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Issue / Return screen.
 * Left panel: Issue a book to a student.
 * Right panel: Look up active issues and return a book.
 */
public class IssueReturnScreen extends JPanel {

    private StorageManager storage;
    private Runnable onDataChanged;

    // Issue fields
    private ModernTextField issueStudentIdField, issueIsbnField, issueDaysField;
    private JLabel issueStudentInfo, issueBookInfo;

    // Return fields
    private ModernTextField returnStudentIdField;
    private DefaultTableModel activeTableModel;
    private ModernTable activeTable;
    private String selectedTransactionId = null;
    private JLabel returnDetailLabel;
    private JButton returnBtn;

    private static final String[] ISSUE_COLS = {"Tx ID", "Student", "Book", "ISBN", "Issue Date", "Due Date", "Status"};

    public IssueReturnScreen(StorageManager storage, Runnable onDataChanged) {
        this.storage = storage;
        this.onDataChanged = onDataChanged;
        setLayout(new GridLayout(1, 2, 1, 0));
        setBackground(Theme.BORDER);
        add(buildIssuePanel());
        add(buildReturnPanel());
    }

    // ─── ISSUE PANEL ─────────────────────────────────────────────────────────────

    private JPanel buildIssuePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG_MANTLE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel title = styled("Issue Book", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel sub   = styled("Assign a book to a student", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);

        issueStudentIdField = makeField("Student ID (e.g. STU001)");
        issueIsbnField      = makeField("Book ISBN");
        issueDaysField      = makeField("Loan Period (days)  — default 14");
        issueDaysField.setText("14");

        issueStudentInfo = styled("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        issueBookInfo    = styled("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);

        issueStudentIdField.getDocument().addDocumentListener(simpleListener(() -> {
            String sid = issueStudentIdField.getText().trim();
            storage.findStudentById(sid).ifPresentOrElse(
                s -> issueStudentInfo.setText("✓  " + s.getName() + " — " + s.getDepartment()),
                () -> issueStudentInfo.setText(sid.isEmpty() ? "" : "Student not found")
            );
        }));

        issueIsbnField.getDocument().addDocumentListener(simpleListener(() -> {
            String isbn = issueIsbnField.getText().trim();
            storage.findBookByIsbn(isbn).ifPresentOrElse(
                b -> issueBookInfo.setText("✓  " + b.getTitle() + "  (" + b.getAvailableQuantity() + " available)"),
                () -> issueBookInfo.setText(isbn.isEmpty() ? "" : "Book not found")
            );
        }));

        ModernButton issueBtn = new ModernButton("Issue Book  →", ModernButton.Variant.PRIMARY);
        issueBtn.setAlignmentX(LEFT_ALIGNMENT);
        issueBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BUTTON_HEIGHT));

        issueBtn.addActionListener(e -> doIssue());

        panel.add(title); panel.add(Box.createVerticalStrut(4)); panel.add(sub);
        panel.add(Box.createVerticalStrut(28));
        panel.add(lbl("Student ID")); panel.add(Box.createVerticalStrut(4)); panel.add(issueStudentIdField);
        panel.add(Box.createVerticalStrut(4)); panel.add(issueStudentInfo);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lbl("Book ISBN")); panel.add(Box.createVerticalStrut(4)); panel.add(issueIsbnField);
        panel.add(Box.createVerticalStrut(4)); panel.add(issueBookInfo);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lbl("Loan Period")); panel.add(Box.createVerticalStrut(4)); panel.add(issueDaysField);
        panel.add(Box.createVerticalStrut(28));
        panel.add(issueBtn);
        panel.add(Box.createVerticalGlue());

        // Info tip
        JLabel tip = styled("ℹ  Both Student ID and ISBN must exist before issuing.", Theme.FONT_SMALL, Theme.TEXT_DISABLED);
        tip.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(tip);

        return panel;
    }

    private void doIssue() {
        String sid = issueStudentIdField.getText().trim();
        String isbn = issueIsbnField.getText().trim();
        int days = 14;
        try { days = Integer.parseInt(issueDaysField.getText().trim()); }
        catch (Exception ex) { /* use default */ }

        issueStudentIdField.setErrored(sid.isEmpty());
        issueIsbnField.setErrored(isbn.isEmpty());
        if (sid.isEmpty() || isbn.isEmpty()) {
            showError("Student ID and ISBN are required."); return;
        }

        String err = storage.issueBook(sid, isbn, days);
        if (err != null) { showError(err); return; }

        showSuccess("Book issued successfully!");
        issueStudentIdField.setText("");
        issueIsbnField.setText("");
        issueDaysField.setText("14");
        issueStudentInfo.setText(""); issueBookInfo.setText("");
        refreshActiveTable(null);
        onDataChanged.run();
    }

    // ─── RETURN PANEL ─────────────────────────────────────────────────────────────

    private JPanel buildReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 24, 28, 28));

        JLabel title = styled("Return Book", Theme.FONT_HEADING, Theme.TEXT_PRIMARY);
        JLabel sub   = styled("Find an active issue and mark as returned", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);

        JPanel headerArea = new JPanel();
        headerArea.setOpaque(false);
        headerArea.setLayout(new BoxLayout(headerArea, BoxLayout.Y_AXIS));
        headerArea.add(title); headerArea.add(Box.createVerticalStrut(4)); headerArea.add(sub);
        headerArea.add(Box.createVerticalStrut(16));

        returnStudentIdField = new ModernTextField("Filter by Student ID (or leave blank for all)");
        returnStudentIdField.getDocument().addDocumentListener(simpleListener(() ->
                refreshActiveTable(returnStudentIdField.getText().trim())));

        headerArea.add(lbl("Filter by Student")); headerArea.add(Box.createVerticalStrut(4));
        headerArea.add(returnStudentIdField);
        headerArea.add(Box.createVerticalStrut(4));

        // Active issues table
        activeTableModel = new DefaultTableModel(ISSUE_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        activeTable = new ModernTable(activeTableModel);
        // Hide TX ID column
        activeTable.getColumnModel().getColumn(0).setMaxWidth(0);
        activeTable.getColumnModel().getColumn(0).setMinWidth(0);
        // Status badge on last column
        activeTable.getColumnModel().getColumn(6).setCellRenderer(ModernTable.statusBadgeRenderer());
        activeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onActiveRowSelected();
        });

        // Detail + return button
        returnDetailLabel = styled("Select an active issue from the table above.", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        returnBtn = new ModernButton("↩  Return Book", ModernButton.Variant.SUCCESS);
        returnBtn.setEnabled(false);
        returnBtn.addActionListener(e -> doReturn());

        JPanel bottomPanel = new JPanel(new BorderLayout(12, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        bottomPanel.add(returnDetailLabel, BorderLayout.CENTER);
        bottomPanel.add(returnBtn, BorderLayout.EAST);

        panel.add(headerArea, BorderLayout.NORTH);
        panel.add(new ModernScrollPane(activeTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshActiveTable(null);
        return panel;
    }

    private void onActiveRowSelected() {
        int row = activeTable.getSelectedRow();
        if (row < 0) {
            selectedTransactionId = null;
            returnDetailLabel.setText("Select an active issue from the table.");
            returnBtn.setEnabled(false);
            return;
        }
        selectedTransactionId = (String) activeTableModel.getValueAt(row, 0);
        String student = (String) activeTableModel.getValueAt(row, 1);
        String book    = (String) activeTableModel.getValueAt(row, 2);
        String due     = (String) activeTableModel.getValueAt(row, 5);
        String status  = (String) activeTableModel.getValueAt(row, 6);
        returnDetailLabel.setText("Student: " + student + "  |  Book: " + book + "  |  Due: " + due);
        returnBtn.setEnabled("ISSUED".equals(status));
    }

    private void doReturn() {
        if (selectedTransactionId == null) return;
        String err = storage.returnBook(selectedTransactionId);
        if (err != null) { showError(err); return; }
        showSuccess("Book returned successfully!");
        selectedTransactionId = null;
        returnDetailLabel.setText("Select an active issue from the table.");
        returnBtn.setEnabled(false);
        refreshActiveTable(returnStudentIdField.getText().trim());
        onDataChanged.run();
    }

    public void refreshActiveTable(String studentFilter) {
        activeTableModel.setRowCount(0);
        List<Transaction> txs = (studentFilter == null || studentFilter.isBlank())
                ? storage.getActiveIssues()
                : storage.getTransactionsByStudent(studentFilter)
                        .stream()
                        .filter(t -> Transaction.STATUS_ISSUED.equals(t.getStatus()))
                        .toList();

        for (Transaction tx : txs) {
            String status = tx.isOverdue() ? "OVERDUE" : tx.getStatus();
            activeTableModel.addRow(new Object[]{
                    tx.getId(), tx.getStudentName(), tx.getBookTitle(),
                    tx.getBookIsbn(), tx.getIssueDate(), tx.getDueDate(), status
            });
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────────

    private ModernTextField makeField(String ph) {
        ModernTextField f = new ModernTextField(ph);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.INPUT_HEIGHT));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JLabel styled(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel lbl(String text) { return styled(text, Theme.FONT_LABEL, Theme.TEXT_SECONDARY); }

    private javax.swing.event.DocumentListener simpleListener(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        };
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
