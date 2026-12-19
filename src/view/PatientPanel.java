package view;

import components.UIUtils;
import dao.PatientDAO;
import model.Patient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 3: Patient Management (no manual ID input in form; auto-generated in MySQL).
 */
public class PatientPanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();

    private Integer selectedPatientId = null;
    private final JLabel modeLabel = new JLabel("Adding New Patient");

    private final JTextField nameField = UIUtils.createStyledTextField(16);
    private final JTextField ageField = UIUtils.createStyledTextField(6);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = UIUtils.createStyledTextField(12);
    private final JTextField addressField = UIUtils.createStyledTextField(20);
    private final JTextField diseaseField = UIUtils.createStyledTextField(18);
    private final JTextField searchField = UIUtils.createStyledTextField(18);

    private final DefaultTableModel tableModel;
    private final JTable patientTable;

    public PatientPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Top Bar: Title + Live Search
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Patient Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setToolTipText("Type Patient ID or Name to filter");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchPatients(); }
            @Override public void removeUpdate(DocumentEvent e) { searchPatients(); }
            @Override public void changedUpdate(DocumentEvent e) { searchPatients(); }
        });

        JButton resetBtn = UIUtils.createSecondaryButton("Clear Search");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchPanel.add(UIUtils.createFormLabel("Search (ID / Name):"));
        searchPanel.add(searchField);
        searchPanel.add(resetBtn);
        topBar.add(searchPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Form Card (Clean 3-column layout without ID field)
        JPanel formCard = UIUtils.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        UIUtils.styleComboBox(genderBox);

        gbc.gridy = 0;
        gbc.weightx = 1.4; gbc.gridx = 0; formCard.add(fieldGroup("FULL NAME *", nameField), gbc);
        gbc.weightx = 0.5; gbc.gridx = 1; formCard.add(fieldGroup("AGE *", ageField), gbc);
        gbc.weightx = 0.8; gbc.gridx = 2; formCard.add(fieldGroup("GENDER *", genderBox), gbc);

        gbc.gridy = 1;
        gbc.weightx = 0.9; gbc.gridx = 0; formCard.add(fieldGroup("PHONE (10 DIGITS) *", phoneField), gbc);
        gbc.weightx = 1.0; gbc.gridx = 1; formCard.add(fieldGroup("MEDICAL COMPLAINT *", diseaseField), gbc);
        gbc.weightx = 1.3; gbc.gridx = 2; formCard.add(fieldGroup("ADDRESS *", addressField), gbc);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        modeLabel.setFont(UIUtils.FONT_SMALL);
        modeLabel.setForeground(UIUtils.TEAL_DARK);
        actionBar.add(modeLabel, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UIUtils.createPrimaryButton("Register Patient");
        JButton updateBtn = UIUtils.createNavyButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear Form");

        addBtn.addActionListener(e -> addPatient());
        updateBtn.addActionListener(e -> updatePatient());
        deleteBtn.addActionListener(e -> deletePatient());
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);
        actionBar.add(btnRow, BorderLayout.EAST);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(10, 8, 2, 8);
        formCard.add(actionBar, gbc);

        // Table Card
        String[] columns = {"ID", "Name", "Age", "Gender", "Phone", "Address", "Medical Complaint"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        UIUtils.styleTable(patientTable);
        patientTable.getColumnModel().getColumn(0).setMaxWidth(60);
        patientTable.getColumnModel().getColumn(2).setMaxWidth(60);
        patientTable.getColumnModel().getColumn(3).setMaxWidth(85);
        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel centerContainer = new JPanel(new BorderLayout(0, 16));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIUtils.createStyledScrollPane(patientTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private JPanel fieldGroup(String labelText, Component input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UIUtils.createFormLabel(labelText), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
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
                UIUtils.showSuccess(this, "Patient registered! Generated ID: #" + patient.getId());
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
        if (selectedPatientId == null) {
            UIUtils.showError(this, "Select a patient row from the table first.");
            return;
        }
        try {
            Patient patient = buildPatientFromForm(true);
            if (patientDAO.updatePatient(patient)) {
                UIUtils.showSuccess(this, "Patient #" + patient.getId() + " updated.");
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
        if (selectedPatientId == null) {
            UIUtils.showError(this, "Select a patient row from the table first.");
            return;
        }
        if (!UIUtils.confirm(this, "Delete Patient #" + selectedPatientId + "? Related appointments and bills will also be removed.")) {
            return;
        }
        try {
            if (patientDAO.deletePatient(selectedPatientId)) {
                UIUtils.showSuccess(this, "Patient deleted.");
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
            ArrayList<Patient> results = query.matches("\\d+")
                    ? patientDAO.searchPatients(Integer.parseInt(query))
                    : patientDAO.searchPatients(query);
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
        if (includeId && selectedPatientId != null) {
            p.setId(selectedPatientId);
        }
        return p;
    }

    private void populateFormFromSelection() {
        int row = patientTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedPatientId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        modeLabel.setText("Editing Patient #" + selectedPatientId);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        ageField.setText(tableModel.getValueAt(row, 2).toString());
        genderBox.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        phoneField.setText(tableModel.getValueAt(row, 4).toString());
        addressField.setText(tableModel.getValueAt(row, 5).toString());
        diseaseField.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void clearForm() {
        selectedPatientId = null;
        modeLabel.setText("Adding New Patient");
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        diseaseField.setText("");
        patientTable.clearSelection();
    }
}
