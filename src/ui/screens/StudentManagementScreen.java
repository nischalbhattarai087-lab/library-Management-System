package ui.screens;

import model.Student;
import storage.StorageManager;
import ui.components.*;
import ui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Student Management screen with Add/Update/Delete/Search.
 */
public class StudentManagementScreen extends JPanel {

    private StorageManager storage;
    private Runnable onDataChanged;

    private ModernTextField idField, nameField, emailField, departmentField, phoneField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;
    private DefaultTableModel tableModel;
    private ModernTable table;
    private ModernTextField searchField;
    private String selectedStudentId = null;

    private static final String[] COLUMNS = {"ID", "Name", "Email", "Department", "Phone"};

    public StudentManagementScreen(StorageManager storage, Runnable onDataChanged) {
        this.storage = storage;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_BASE);
        buildUI();
        refreshTable(null);
    }

    private void buildUI() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildFormPanel(), buildTablePanel());
        split.setDividerLocation(320);
        split.setDividerSize(1);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG_MANTLE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel header = makeHeader("Student Management", "Add or manage registered students");

        idField          = makeField("Student ID  *  (unique, e.g. STU001)");
        nameField        = makeField("Full Name *");
        emailField       = makeField("Email Address *");
        departmentField  = makeField("Department / Class");
        phoneField       = makeField("Phone Number");

        addBtn    = new ModernButton("Add Student");
        updateBtn = new ModernButton("Update", ModernButton.Variant.SECONDARY);
        deleteBtn = new ModernButton("Delete", ModernButton.Variant.DANGER);
        clearBtn  = new ModernButton("Clear", ModernButton.Variant.GHOST);

        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        JPanel btnRow1 = buildBtnRow(addBtn, updateBtn);
        JPanel btnRow2 = buildBtnRow(deleteBtn, clearBtn);

        panel.add(header);
        panel.add(Box.createVerticalStrut(20));
        panel.add(formLabel("Student ID"));   panel.add(Box.createVerticalStrut(4)); panel.add(idField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(formLabel("Full Name"));    panel.add(Box.createVerticalStrut(4)); panel.add(nameField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(formLabel("Email"));        panel.add(Box.createVerticalStrut(4)); panel.add(emailField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(formLabel("Department"));   panel.add(Box.createVerticalStrut(4)); panel.add(departmentField);
        panel.add(Box.createVerticalStrut(12));
        panel.add(formLabel("Phone"));        panel.add(Box.createVerticalStrut(4)); panel.add(phoneField);
        panel.add(Box.createVerticalStrut(24));
        panel.add(btnRow1); panel.add(Box.createVerticalStrut(8)); panel.add(btnRow2);

        wireActions();
        header.setAlignmentX(LEFT_ALIGNMENT);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 24));

        searchField = new ModernTextField("Search by name, ID, department...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(searchField.getText()); }
        });

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new ModernTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populate(); });

        JLabel titleLbl = new JLabel("Registered Students");
        titleLbl.setFont(Theme.FONT_SUBHEAD);
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(searchField, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new ModernScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void wireActions() {
        addBtn.addActionListener(e -> {
            if (!validateForm()) return;
            Student s = new Student(idField.getText().trim(), nameField.getText().trim(),
                    emailField.getText().trim(), departmentField.getText().trim(), phoneField.getText().trim());
            if (!storage.addStudent(s)) {
                showError("Student ID already exists: " + s.getId());
                idField.setErrored(true);
                return;
            }
            showSuccess("Student added!");
            clearForm(); refreshTable(null); onDataChanged.run();
        });

        updateBtn.addActionListener(e -> {
            if (selectedStudentId == null || !validateForm()) return;
            Student s = new Student(selectedStudentId, nameField.getText().trim(),
                    emailField.getText().trim(), departmentField.getText().trim(), phoneField.getText().trim());
            storage.updateStudent(s);
            showSuccess("Student updated!");
            clearForm(); refreshTable(null); onDataChanged.run();
        });

        deleteBtn.addActionListener(e -> {
            if (selectedStudentId == null) return;
            int c = JOptionPane.showConfirmDialog(this, "Delete student: " + nameField.getText() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c == JOptionPane.YES_OPTION) {
                storage.deleteStudent(selectedStudentId);
                showSuccess("Student deleted.");
                clearForm(); refreshTable(null); onDataChanged.run();
            }
        });

        clearBtn.addActionListener(e -> clearForm());
    }

    private void populate() {
        int row = table.getSelectedRow();
        if (row < 0) { clearForm(); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        storage.getAllStudents().stream().filter(s -> s.getId().equals(id)).findFirst().ifPresent(s -> {
            selectedStudentId = s.getId();
            idField.setText(s.getId()); idField.setEnabled(false);
            nameField.setText(s.getName());
            emailField.setText(s.getEmail());
            departmentField.setText(s.getDepartment());
            phoneField.setText(s.getPhone());
            updateBtn.setEnabled(true); deleteBtn.setEnabled(true); addBtn.setEnabled(false);
        });
    }

    private void clearForm() {
        selectedStudentId = null;
        idField.setText(""); idField.setEnabled(true);
        nameField.setText(""); emailField.setText("");
        departmentField.setText(""); phoneField.setText("");
        idField.setErrored(false); nameField.setErrored(false); emailField.setErrored(false);
        updateBtn.setEnabled(false); deleteBtn.setEnabled(false); addBtn.setEnabled(true);
        table.clearSelection();
    }

    private boolean validateForm() {
        boolean ok = true;
        if (idField.isEnabled() && idField.getText().isBlank()) { idField.setErrored(true); ok = false; }
        if (nameField.getText().isBlank()) { nameField.setErrored(true); ok = false; }
        if (emailField.getText().isBlank()) { emailField.setErrored(true); ok = false; }
        if (!ok) showError("Please fill in required fields.");
        return ok;
    }

    public void refreshTable(String query) {
        tableModel.setRowCount(0);
        List<Student> students = query == null || query.isBlank()
                ? storage.getAllStudents() : storage.searchStudents(query);
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getEmail(), s.getDepartment(), s.getPhone()});
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────────

    private JPanel makeHeader(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title); t.setFont(Theme.FONT_HEADING); t.setForeground(Theme.TEXT_PRIMARY); t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel s = new JLabel(sub);   s.setFont(Theme.FONT_SMALL);   s.setForeground(Theme.TEXT_SECONDARY); s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }

    private ModernTextField makeField(String ph) {
        ModernTextField f = new ModernTextField(ph);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.INPUT_HEIGHT));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(Theme.FONT_LABEL); l.setForeground(Theme.TEXT_SECONDARY); l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JPanel buildBtnRow(JButton a, JButton b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0)); p.setOpaque(false);
        p.add(a); p.add(b);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BUTTON_HEIGHT)); p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
