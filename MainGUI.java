import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainGUI extends JFrame {
    private MemberManager manager;
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtFirst, txtLast, txtBaseFee, txtPerf, txtSearch, txtTrainerName, txtTrainerFee;
    private JComboBox<String> cmbType;
    private JLabel lblTrainerName, lblTrainerFee;
    private String filePath = "members.csv";

    public MainGUI() {
        manager = new MemberManager();
        setTitle("Member Management System - GUI Version");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ====== Table ======
        model = new DefaultTableModel(new String[]{
                "ID", "First Name", "Last Name", "Type", "Base Fee", "Performance"
        }, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // ====== Form Panel ======
        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));

        txtFirst = new JTextField();
        txtLast = new JTextField();
        txtBaseFee = new JTextField();
        txtPerf = new JTextField();
        txtTrainerName = new JTextField();
        txtTrainerFee = new JTextField();

        JLabel lblFirst = new JLabel("First Name:");
        JLabel lblLast = new JLabel("Last Name:");
        JLabel lblBase = new JLabel("Base Fee:");
        JLabel lblPerf = new JLabel("Performance:");
        JLabel lblType = new JLabel("Member Type:");

        String[] types = {"Regular", "Trainer"};
        cmbType = new JComboBox<>(types);

        lblTrainerName = new JLabel("Trainer Name:");
        lblTrainerFee = new JLabel("Trainer Fee:");

        // Default hidden trainer fields
        lblTrainerName.setVisible(false);
        txtTrainerName.setVisible(false);
        lblTrainerFee.setVisible(false);
        txtTrainerFee.setVisible(false);

        // Show/Hide trainer fields based on selection
        cmbType.addActionListener(e -> {
            boolean isTrainer = cmbType.getSelectedItem().toString().equals("Trainer");
            lblTrainerName.setVisible(isTrainer);
            txtTrainerName.setVisible(isTrainer);
            lblTrainerFee.setVisible(isTrainer);
            txtTrainerFee.setVisible(isTrainer);
        });

        form.add(lblFirst);
        form.add(txtFirst);
        form.add(lblLast);
        form.add(txtLast);
        form.add(lblBase);
        form.add(txtBaseFee);
        form.add(lblPerf);
        form.add(txtPerf);
        form.add(lblType);
        form.add(cmbType);
        form.add(lblTrainerName);
        form.add(txtTrainerName);
        form.add(lblTrainerFee);
        form.add(txtTrainerFee);

        // ====== Buttons ======
        JPanel buttons = new JPanel(new GridLayout(2, 5, 10, 10));

        JButton btnAdd = new JButton("Add Member");
        JButton btnDelete = new JButton("Delete Member");
        JButton btnUpdate = new JButton("Update Member");
        JButton btnSearch = new JButton("Search");
        JButton btnLoad = new JButton("Load File");
        JButton btnSave = new JButton("Save File");
        JButton btnSortName = new JButton("Sort by Name");
        JButton btnSortPerf = new JButton("Sort by Performance");
        JButton btnSortFee = new JButton("Sort by Base Fee");
        JButton btnClear = new JButton("Clear Fields");
        JButton btnMessage = new JButton("Send Message / Discount");

        txtSearch = new JTextField();

        buttons.add(btnAdd);
        buttons.add(btnDelete);
        buttons.add(btnUpdate);
        buttons.add(btnSearch);
        buttons.add(btnLoad);
        buttons.add(btnSave);
        buttons.add(btnSortName);
        buttons.add(btnSortPerf);
        buttons.add(btnSortFee);
        buttons.add(btnClear);
        buttons.add(btnMessage);
        btnMessage.addActionListener(e -> openMessageWindow());


        // ====== Layout ======
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.NORTH);
        topPanel.add(buttons, BorderLayout.CENTER);
        topPanel.add(txtSearch, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ====== Button Actions ======
        btnAdd.addActionListener(e -> addMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnSearch.addActionListener(e -> searchMember());
        btnLoad.addActionListener(e -> loadMembers());
        btnSave.addActionListener(e -> saveMembers());
        btnSortName.addActionListener(e -> {
            manager.sortByName();
            refreshTable(manager.getAllMembers());
            JOptionPane.showMessageDialog(this,
                    "Members have been sorted by Name successfully!",
                    "Sorting Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        btnSortPerf.addActionListener(e -> {
            manager.sortByPerformance();
            refreshTable(manager.getAllMembers());
            JOptionPane.showMessageDialog(this,
                    "Members have been sorted by Performance Rating successfully!",
                    "Sorting Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        btnSortFee.addActionListener(e -> {
            manager.sortByBaseFee();
            refreshTable(manager.getAllMembers());
            JOptionPane.showMessageDialog(this,
                    "Members have been sorted by Base Fee successfully!",
                    "Sorting Complete",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        btnClear.addActionListener(e -> clearFields());

        // Load sample data
        try {
            manager.loadFromFile(filePath);
            refreshTable(manager.getAllMembers());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No existing file found. Creating sample data.");
            try {
                manager.createSampleFile(filePath);
                manager.loadFromFile(filePath);
                refreshTable(manager.getAllMembers());
            } catch (IOException ioException) {
                JOptionPane.showMessageDialog(this, "Error creating sample file: " + ioException.getMessage());
            }
        }
    }

    // ====== Helper Methods ======
    private void refreshTable(List<Member> members) {
        model.setRowCount(0);
        for (Member m : members) {
            model.addRow(new Object[]{
                    m.getId(), m.getFirstName(), m.getLastName(),
                    m.getClass().getSimpleName(), m.getBaseFee(), m.getPerformanceRating()
            });
        }
    }

    private void openMessageWindow() {
    JDialog dialog = new JDialog(this, "Send Message or Discount", true);
    dialog.setSize(400, 350);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new GridLayout(6, 2, 10, 10));

    JTextField txtId = new JTextField();
    JComboBox<String> cmbType = new JComboBox<>(new String[]{"Reminder", "Appreciation", "Discount"});
    JTextArea txtMessage = new JTextArea(5, 20);
    JScrollPane scroll = new JScrollPane(txtMessage);
    JTextField txtDiscount = new JTextField();
    txtDiscount.setEnabled(false); // Only enable for Discount

    JButton btnSend = new JButton("Save Message");
    JButton btnCancel = new JButton("Cancel");

    dialog.add(new JLabel("Member ID:"));
    dialog.add(txtId);
    dialog.add(new JLabel("Message Type:"));
    dialog.add(cmbType);
    dialog.add(new JLabel("Custom Message:"));
    dialog.add(scroll);
    dialog.add(new JLabel("Discount % (e.g. 10):"));
    dialog.add(txtDiscount);
    dialog.add(btnSend);
    dialog.add(btnCancel);

    // Enable/disable discount field
    cmbType.addActionListener(e -> {
        String selected = (String) cmbType.getSelectedItem();
        txtDiscount.setEnabled("Discount".equals(selected));
    });

    btnSend.addActionListener(e -> {
        String id = txtId.getText().trim();
        String type = (String) cmbType.getSelectedItem();
        String msg = txtMessage.getText().trim();

        if (id.isEmpty() || msg.isEmpty()) {
            JOptionPane.showMessageDialog(dialog,
                    "Please enter both Member ID and a message.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Member m = manager.findById(id);
        if (m == null) {
            JOptionPane.showMessageDialog(dialog,
                    "Member not found.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String filename = type.toLowerCase() + "_" + id + "_" +
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";

        String content = "Date: " + java.time.LocalDate.now() + "\n" +
                "To: " + m.getFirstName() + " " + m.getLastName() + " (ID: " + m.getId() + ")\n\n" +
                "Subject: " + type + "\n\n" +
                msg + "\n\n";

        if ("Discount".equals(type)) {
            try {
                double discount = Double.parseDouble(txtDiscount.getText().trim()) / 100.0;
                if (discount <= 0 || discount >= 1) throw new NumberFormatException();
                manager.awardDiscount(id, discount);
                manager.saveToFile(filePath);
                content += String.format("Discount applied: %.1f%%\nNew monthly fee: %.2f\n",
                        discount * 100, m.calculateFee());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid discount value.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            java.nio.file.Files.write(java.nio.file.Paths.get(filename),
                    content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(dialog,
                    "Message saved successfully!\nFile: " + filename,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog,
                    "Error saving file: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    });

    btnCancel.addActionListener(e -> dialog.dispose());
    dialog.setVisible(true);
}


    private void addMember() {
    // Validate empty fields first
    if (txtFirst.getText().trim().isEmpty() ||
        txtLast.getText().trim().isEmpty() ||
        txtBaseFee.getText().trim().isEmpty() ||
        txtPerf.getText().trim().isEmpty()) {

        JOptionPane.showMessageDialog(this,
            "Please fill in all required fields (First Name, Last Name, Base Fee, Performance).",
            "Input Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    try {
        String first = txtFirst.getText().trim();
        String last = txtLast.getText().trim();
        double fee = Double.parseDouble(txtBaseFee.getText().trim());
        double perf = Double.parseDouble(txtPerf.getText().trim());
        String id = manager.generateId();

        Member m = new RegularMember(id, first, last, fee, perf);
        manager.addMember(m);
        refreshTable(manager.getAllMembers());
        JOptionPane.showMessageDialog(this, "Member added successfully!");
        clearFields();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
            "Base Fee and Performance must be valid numbers.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Error adding member: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a member to delete.");
            return;
        }
        String id = model.getValueAt(row, 0).toString();
        if (manager.deleteMemberById(id)) {
            refreshTable(manager.getAllMembers());
            JOptionPane.showMessageDialog(this, "Member deleted.");
        }
    }

    private void updateMember() {
    int row = table.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this,
            "Please select a member from the table to update.",
            "No Selection",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (txtFirst.getText().trim().isEmpty() ||
        txtLast.getText().trim().isEmpty() ||
        txtBaseFee.getText().trim().isEmpty() ||
        txtPerf.getText().trim().isEmpty()) {

        JOptionPane.showMessageDialog(this,
            "All fields must be filled before updating.",
            "Input Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    String id = model.getValueAt(row, 0).toString();
    try {
        String first = txtFirst.getText().trim();
        String last = txtLast.getText().trim();
        double fee = Double.parseDouble(txtBaseFee.getText().trim());
        double perf = Double.parseDouble(txtPerf.getText().trim());
        manager.updateMemberDetails(id, first, last, fee, perf);
        refreshTable(manager.getAllMembers());
        JOptionPane.showMessageDialog(this, "Member updated successfully!");
        clearFields();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
            "Base Fee and Performance must be valid numbers.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Error updating member: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

    private void searchMember() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            refreshTable(manager.getAllMembers());
            return;
        }
        List<Member> results = manager.findByName(query);
        refreshTable(results);
    }

    private void loadMembers() {
        try {
            manager.loadFromFile(filePath);
            refreshTable(manager.getAllMembers());
            JOptionPane.showMessageDialog(this, "File loaded successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage());
        }
    }

    private void saveMembers() {
        try {
            manager.saveToFile(filePath);
            JOptionPane.showMessageDialog(this, "Members saved successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtFirst.setText("");
        txtLast.setText("");
        txtBaseFee.setText("");
        txtPerf.setText("");
        txtTrainerName.setText("");
        txtTrainerFee.setText("");
        txtSearch.setText("");
        cmbType.setSelectedIndex(0);
        table.clearSelection();
    }

    private double parseDoubleSafe(String text, double def) {
        try {
            return Double.parseDouble(text.trim());
        } catch (Exception e) {
            return def;
        }
    }

    // ====== MAIN ======
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}
