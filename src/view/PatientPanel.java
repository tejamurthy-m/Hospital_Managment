package view;

import components.UIUtils;
import dao.PatientDAO;
import model.Patient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 3: Patient Management (Register, View, Update, Delete, Search).
 */
public class PatientPanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();

    private final JTextField idField = UIUtils.createStyledTextField(8);
    private final JTextField nameField = UIUtils.createStyledTextField(18);
    private final JTextField ageField = UIUtils.createStyledTextField(6);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = UIUtils.createStyledTextField(14);
    private final JTextField addressField = UIUtils.createStyledTextField(22);
    private final JTextField diseaseField = UIUtils.createStyledTextField(22);
    private final JTextField searchField = UIUtils.createStyledTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable patientTable;

    public PatientPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header + Search Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Patient Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setToolTipText("Search by Patient ID or Name");
        JButton searchBtn = UIUtils.createNavyButton("Search");
        JButton resetBtn = UIUtils.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> searchPatients());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchPanel.add(new JLabel("Search (ID/Name):"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);
        topBar.add(searchPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = UIUtils.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        idField.setEditable(false);
        idField.setBackground(UIUtils.BG_LIGHT);
        genderBox.setFont(UIUtils.FONT_REGULAR);

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Patient ID (Auto)"), gbc);
        gbc.gridx = 1; formCard.add(idField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Full Name *"), gbc);
        gbc.gridx = 3; formCard.add(nameField, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Age *"), gbc);
        gbc.gridx = 5; formCard.add(ageField, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Gender *"), gbc);
        gbc.gridx = 1; formCard.add(genderBox, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Phone (10 digits) *"), gbc);
        gbc.gridx = 3; formCard.add(phoneField, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Medical Complaint *"), gbc);
        gbc.gridx = 5; formCard.add(diseaseField, gbc);

        // Row 2
        gbc.gridy = 2;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Address *"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formCard.add(addressField, gbc);
        gbc.gridwidth = 1;

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UIUtils.createPrimaryButton("Register Patient");
        JButton updateBtn = UIUtils.createNavyButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);

        gbc.gridx = 4;
        gbc.gridwidth = 2;
        formCard.add(btnRow, gbc);

        // Table
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Address", "Medical Complaint"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        UIUtils.styleTable(patientTable);
        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(patientTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            loadTable(patientDAO.getAllPatients());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error loading patients: " + ex.getMessage());
        }
    }

    private void loadTable(ArrayList<Patient> patients) {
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
            Patient patient = buildPatientFromForm(false);
            if (patientDAO.addPatient(patient)) {
                UIUtils.showSuccess(this, "Patient registered successfully! Generated ID: " + patient.getId());
                clearForm();
                refreshData();
            }
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Please enter a valid numeric age.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while registering patient: " + ex.getMessage());
        }
    }

    private void updatePatient() {
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Please select a patient from the table to update.");
            return;
        }
        try {
            Patient patient = buildPatientFromForm(true);
            if (patientDAO.updatePatient(patient)) {
                UIUtils.showSuccess(this, "Patient record updated successfully.");
                clearForm();
                refreshData();
            } else {
                UIUtils.showError(this, "Patient record not found.");
            }
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Please enter a valid numeric age.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while updating patient: " + ex.getMessage());
        }
    }

    private void deletePatient() {
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Please select a patient from the table to delete.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        if (!UIUtils.confirm(this, "Delete Patient #" + id + "? Related appointments and bills will also be removed.")) {
            return;
        }
        try {
            if (patientDAO.deletePatient(id)) {
                UIUtils.showSuccess(this, "Patient deleted successfully.");
                clearForm();
                refreshData();
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while deleting patient: " + ex.getMessage());
        }
    }

    private void searchPatients() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshData();
            return;
        }
        try {
            ArrayList<Patient> results;
            if (query.matches("\\d+")) {
                results = patientDAO.searchPatients(Integer.parseInt(query));
            } else {
                results = patientDAO.searchPatients(query);
            }
            loadTable(results);
        } catch (SQLException ex) {
            UIUtils.showError(this, "Search failed: " + ex.getMessage());
        }
    }

    private Patient buildPatientFromForm(boolean includeId) {
        int age = Integer.parseInt(ageField.getText().trim());
        Patient p = new Patient(
                nameField.getText(),
                age,
                (String) genderBox.getSelectedItem(),
                phoneField.getText(),
                addressField.getText(),
                diseaseField.getText()
        );
        if (includeId) {
            p.setId(Integer.parseInt(idField.getText().trim()));
        }
        return p;
    }

    private void populateFormFromSelection() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            return;
        }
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
        patientTable.clearSelection();
    }
}
