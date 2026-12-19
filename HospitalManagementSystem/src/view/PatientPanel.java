package view;

import components.UIStyle;
import dao.PatientDAO;
import model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 3: Patient Management Panel (CRUD + Search).
 */
public class PatientPanel extends JPanel {

    private final JTextField idField = UIStyle.createTextField();
    private final JTextField nameField = UIStyle.createTextField();
    private final JTextField ageField = UIStyle.createTextField();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = UIStyle.createTextField();
    private final JTextField addressField = UIStyle.createTextField();
    private final JTextField diseaseField = UIStyle.createTextField();
    private final JTextField searchField = UIStyle.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PatientDAO patientDAO = new PatientDAO();

    public PatientPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Bar: Title + Search
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(UIStyle.BG_LIGHT);

        JLabel title = new JLabel("Patient Management");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.TEXT_DARK);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setBackground(UIStyle.BG_LIGHT);
        searchField.setPreferredSize(new Dimension(220, 34));
        JButton searchBtn = UIStyle.createButton("Search", UIStyle.LIGHT_BLUE);
        JButton resetBtn = UIStyle.createButton("Show All", UIStyle.NAVY);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        // Form Card
        JPanel formCard = UIStyle.createCardPanel();
        formCard.setLayout(new BorderLayout(0, 12));

        idField.setEditable(false);
        idField.setBackground(UIStyle.BG_LIGHT);
        genderBox.setFont(UIStyle.FONT_BODY);

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 4, 12, 10));
        fieldsGrid.setBackground(UIStyle.WHITE);
        fieldsGrid.add(labeled("Patient ID (Auto)", idField));
        fieldsGrid.add(labeled("Full Name *", nameField));
        fieldsGrid.add(labeled("Age *", ageField));
        fieldsGrid.add(labeled("Gender *", genderBox));
        fieldsGrid.add(labeled("Phone (10 digits) *", phoneField));
        fieldsGrid.add(labeled("Address *", addressField));
        fieldsGrid.add(labeled("Medical Complaint *", diseaseField));
        fieldsGrid.add(new JPanel() {{ setBackground(UIStyle.WHITE); }});

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(UIStyle.WHITE);
        JButton addBtn = UIStyle.createButton("Register Patient", UIStyle.TEAL);
        JButton updateBtn = UIStyle.createButton("Update", UIStyle.LIGHT_BLUE);
        JButton deleteBtn = UIStyle.createButton("Delete", UIStyle.DANGER);
        JButton clearBtn = UIStyle.createButton("Clear", UIStyle.TEXT_MUTED);
        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // Table Card
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Age", "Gender", "Phone", "Address", "Medical Complaint"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_COLOR));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(UIStyle.BG_LIGHT);
        center.add(formCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // Event Listeners
        addBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> searchPatients());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromRow(table.getSelectedRow());
            }
        });

        refreshTable();
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(UIStyle.WHITE);
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.FONT_SMALL);
        lbl.setForeground(UIStyle.TEXT_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public void refreshTable() {
        try {
            loadRows(patientDAO.getAllPatients());
        } catch (SQLException ex) {
            showError("Failed to load patients: " + ex.getMessage());
        }
    }

    private void searchPatients() {
        try {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                refreshTable();
            } else {
                loadRows(patientDAO.searchPatients(keyword));
            }
        } catch (SQLException ex) {
            showError("Search failed: " + ex.getMessage());
        }
    }

    private void loadRows(ArrayList<Patient> patients) {
        tableModel.setRowCount(0);
        for (Patient p : patients) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getAge(), p.getGender(),
                    p.getPhone(), p.getAddress(), p.getDisease()
            });
        }
    }

    private void addPatient() {
        try {
            Patient p = buildPatientFromForm(0);
            patientDAO.addPatient(p);
            JOptionPane.showMessageDialog(this, "Patient registered successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void updatePatient() {
        if (idField.getText().trim().isEmpty()) {
            showWarning("Please select a patient from the table to update.");
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Patient p = buildPatientFromForm(id);
            patientDAO.updatePatient(p);
            JOptionPane.showMessageDialog(this, "Patient updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void deletePatient() {
        if (idField.getText().trim().isEmpty()) {
            showWarning("Please select a patient from the table to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected patient record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            patientDAO.deletePatient(id);
            JOptionPane.showMessageDialog(this, "Patient deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            showError("Cannot delete patient (may have linked appointments or bills): " + ex.getMessage());
        }
    }

    private Patient buildPatientFromForm(int id) {
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Age must be a valid integer.");
        }
        return new Patient(
                id,
                nameField.getText(),
                age,
                (String) genderBox.getSelectedItem(),
                phoneField.getText(),
                addressField.getText(),
                diseaseField.getText()
        );
    }

    private void populateFormFromRow(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        ageField.setText(tableModel.getValueAt(row, 2).toString());
        genderBox.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        phoneField.setText(tableModel.getValueAt(row, 4).toString());
        addressField.setText(tableModel.getValueAt(row, 5).toString());
        diseaseField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        diseaseField.setText("");
        table.clearSelection();
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
