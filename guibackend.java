import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Vector;

public class ResourceLendingSystem extends JFrame {
    private JTextField txtResource, txtBorrower, txtDateLent, txtDueDate;
    private DefaultTableModel tableModel;
    private JTable table;
    private final String FILE_NAME = "lending_logs.dat";

    public ResourceLendingSystem() {
        setTitle("Resource Lending Logs");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Top Input Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        txtResource = new JTextField();
        txtBorrower = new JTextField();
        txtDateLent = new JTextField();
        txtDueDate = new JTextField();

        inputPanel.add(new JLabel("Resource Name:"));
        inputPanel.add(txtResource);
        inputPanel.add(new JLabel("Borrower Name:"));
        inputPanel.add(txtBorrower);
        inputPanel.add(new JLabel("Date Lent (dd-mm-yyyy):"));
        inputPanel.add(txtDateLent);
        inputPanel.add(new JLabel("Due Date (dd-mm-yyyy):"));
        inputPanel.add(txtDueDate);

        // --- Buttons ---
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Add Log");
        JButton btnDelete = new JButton("Delete Log");
        JButton btnSave = new JButton("Save Logs");
        JButton btnLoad = new JButton("Load Logs");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnLoad);

        // --- Table ---
        String[] columns = {"Resource", "Borrower", "Date Lent", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // --- Add to main panel ---
        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        add(panel);

        // --- Button Actions ---
        btnAdd.addActionListener(e -> addLog());
        btnDelete.addActionListener(e -> deleteLog());
        btnSave.addActionListener(e -> saveLogs());
        btnLoad.addActionListener(e -> loadLogs());

        loadLogs(); // load existing logs when app starts
    }

    private void addLog() {
        String resource = txtResource.getText().trim();
        String borrower = txtBorrower.getText().trim();
        String dateLent = txtDateLent.getText().trim();
        String dueDate = txtDueDate.getText().trim();

        if (resource.isEmpty() || borrower.isEmpty() || dateLent.isEmpty() || dueDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.addRow(new Object[]{resource, borrower, dateLent, dueDate});
        clearFields();
    }

    private void deleteLog() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Please select a log to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        tableModel.removeRow(selected);
    }

    private void saveLogs() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            Vector<Vector> data = tableModel.getDataVector();
            oos.writeObject(data);
            JOptionPane.showMessageDialog(this, "Logs saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving logs: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadLogs() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            Vector<Vector> data = (Vector<Vector>) ois.readObject();
            tableModel.setRowCount(0);
            for (Vector row : data) {
                tableModel.addRow(row);
            }
        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh...");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading logs: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtResource.setText("");
        txtBorrower.setText("");
        txtDateLent.setText("");
        txtDueDate.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ResourceLendingSystem().setVisible(true));
    }
}
