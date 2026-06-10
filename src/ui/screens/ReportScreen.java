package ui.screens;

import model.Transaction;
import storage.StorageManager;
import ui.components.*;
import ui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.List;

/**
 * Reports screen displaying all transactions with filter options and CSV export.
 */
public class ReportScreen extends JPanel {

    private StorageManager storage;
    private DefaultTableModel tableModel;
    private ModernTable table;
    private JComboBox<String> filterBox;

    private static final String[] COLUMNS = {"Tx ID", "Student ID", "Student Name", "Book Title", "ISBN", "Issue Date", "Due Date", "Return Date", "Status"};
    private static final String[] FILTER_OPTIONS = {"All Transactions", "Active Issues Only", "Returned Only", "Overdue Only"};

    public ReportScreen(StorageManager storage) {
        this.storage = storage;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_BASE);
        buildUI();
    }

    private void buildUI() {
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
    }

    private JPanel buildToolbar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));

        JLabel title = new JLabel("Transaction Reports");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel sub = new JLabel("Full history of all book issues and returns");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel titleArea = new JPanel();
        titleArea.setOpaque(false);
        titleArea.setLayout(new BoxLayout(titleArea, BoxLayout.Y_AXIS));
        titleArea.add(title);
        titleArea.add(Box.createVerticalStrut(4));
        titleArea.add(sub);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        filterBox = new JComboBox<>(FILTER_OPTIONS);
        filterBox.setFont(Theme.FONT_BODY);
        filterBox.setBackground(Theme.BG_SURFACE);
        filterBox.setForeground(Theme.TEXT_PRIMARY);
        filterBox.setFocusable(false);
        filterBox.setPreferredSize(new Dimension(200, Theme.BUTTON_HEIGHT));
        filterBox.addActionListener(e -> refresh());

        ModernButton exportBtn = new ModernButton("Export CSV", ModernButton.Variant.SECONDARY);
        exportBtn.addActionListener(e -> exportCsv());

        ModernButton refreshBtn = new ModernButton("↻ Refresh", ModernButton.Variant.GHOST);
        refreshBtn.addActionListener(e -> refresh());

        controls.add(filterBox);
        controls.add(refreshBtn);
        controls.add(exportBtn);

        panel.add(titleArea, BorderLayout.WEST);
        panel.add(controls, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildTableArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_BASE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 28, 24, 28));

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new ModernTable(tableModel);

        // Status badge on status column (index 8)
        table.getColumnModel().getColumn(8).setCellRenderer(ModernTable.statusBadgeRenderer());

        // Narrow the ID columns
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);

        panel.add(new ModernScrollPane(table), BorderLayout.CENTER);

        // Summary bar at the bottom
        JPanel summaryBar = buildSummaryBar();
        panel.add(summaryBar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildSummaryBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 8));
        bar.setBackground(Theme.BG_MANTLE);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        JLabel totalLbl    = statLabel("Total Transactions: ");
        JLabel issuedLbl   = statLabel("Issued: ");
        JLabel returnedLbl = statLabel("Returned: ");

        bar.add(totalLbl);
        bar.add(issuedLbl);
        bar.add(returnedLbl);

        // Refresh summary when data changes
        bar.putClientProperty("totalLbl", totalLbl);
        bar.putClientProperty("issuedLbl", issuedLbl);
        bar.putClientProperty("returnedLbl", returnedLbl);

        return bar;
    }

    public void refresh() {
        tableModel.setRowCount(0);
        int filterIdx = filterBox.getSelectedIndex();
        List<Transaction> txs = storage.getAllTransactions();

        List<Transaction> filtered = switch (filterIdx) {
            case 1 -> txs.stream().filter(t -> Transaction.STATUS_ISSUED.equals(t.getStatus())).toList();
            case 2 -> txs.stream().filter(t -> Transaction.STATUS_RETURNED.equals(t.getStatus())).toList();
            case 3 -> txs.stream().filter(Transaction::isOverdue).toList();
            default -> txs;
        };

        for (Transaction tx : filtered) {
            String status = tx.isOverdue() && Transaction.STATUS_ISSUED.equals(tx.getStatus())
                    ? "OVERDUE" : tx.getStatus();
            tableModel.addRow(new Object[]{
                    tx.getId(), tx.getStudentId(), tx.getStudentName(),
                    tx.getBookTitle(), tx.getBookIsbn(),
                    tx.getIssueDate(), tx.getDueDate(),
                    tx.getReturnDate().isEmpty() ? "—" : tx.getReturnDate(),
                    status
            });
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as CSV");
        chooser.setSelectedFile(new File("library_report_" + java.time.LocalDate.now() + ".csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println(String.join(",", COLUMNS));
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    if (j > 0) sb.append(",");
                    Object val = tableModel.getValueAt(i, j);
                    sb.append(val != null ? val.toString() : "");
                }
                pw.println(sb);
            }
            showSuccess("Report exported to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            showError("Failed to export: " + ex.getMessage());
        }
    }

    private JLabel statLabel(String prefix) {
        JLabel lbl = new JLabel(prefix + "—");
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        return lbl;
    }

    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    private void showSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
