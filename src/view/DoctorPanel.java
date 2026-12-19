package view;

import components.UIUtils;
import dao.DoctorDAO;
import model.Doctor;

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
 * Module 4: Doctor Management (full CRUD for Admin, read-only directory for standard Users).
 */
public class DoctorPanel extends JPanel {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    private Integer selectedDoctorId = null;
    private final JLabel modeLabel = new JLabel("Adding New Doctor");

    private final JTextField nameField = UIUtils.createStyledTextField(16);
    private final JTextField specializationField = UIUtils.createStyledTextField(16);
    private final JTextField phoneField = UIUtils.createStyledTextField(12);
    private final JTextField feeField = UIUtils.createStyledTextField(10);
    private final JTextField searchField = UIUtils.createStyledTextField(16);
    private final JComboBox<String> specFilterBox = new JComboBox<>(new String[]{"All Specializations"});

    private final DefaultTableModel tableModel;
    private final JTable doctorTable;

    public DoctorPanel() {
        this(false);
    }

    public DoctorPanel(boolean readOnly) {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Top Bar + Live Search
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel(readOnly ? "Find a Doctor" : "Doctor Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setToolTipText("Type Doctor ID, Name, or Specialization");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchDoctors(); }
            @Override public void removeUpdate(DocumentEvent e) { searchDoctors(); }
            @Override public void changedUpdate(DocumentEvent e) { searchDoctors(); }
        });

        UIUtils.styleComboBox(specFilterBox);
        specFilterBox.addActionListener(e -> applyFilters());

        JButton resetBtn = UIUtils.createSecondaryButton("Clear");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            specFilterBox.setSelectedIndex(0);
            refreshData();
        });
        searchPanel.add(UIUtils.createFormLabel("Specialization:"));
        searchPanel.add(specFilterBox);
        searchPanel.add(UIUtils.createFormLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(resetBtn);
        topBar.add(searchPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Doctor Name", "Specialization", "Phone", "Consultation Fee (Rs.)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        doctorTable = new JTable(tableModel);
        UIUtils.styleTable(doctorTable);
        doctorTable.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel centerContainer = new JPanel(new BorderLayout(0, 16));
        centerContainer.setOpaque(false);

        if (!readOnly) {
            JPanel formCard = buildCrudFormCard();
            centerContainer.add(formCard, BorderLayout.NORTH);
            doctorTable.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    populateFormFromSelection();
                }
            });
        }

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(UIUtils.createStyledScrollPane(doctorTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    private JPanel buildCrudFormCard() {
        JPanel formCard = UIUtils.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.gridx = 0; formCard.add(fieldGroup("DOCTOR NAME *", nameField), gbc);
        gbc.gridx = 1; formCard.add(fieldGroup("SPECIALIZATION *", specializationField), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(fieldGroup("PHONE (10 DIGITS) *", phoneField), gbc);
        gbc.gridx = 1; formCard.add(fieldGroup("CONSULTATION FEE (RS.) *", feeField), gbc);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        modeLabel.setFont(UIUtils.FONT_SMALL);
        modeLabel.setForeground(UIUtils.TEAL_DARK);
        actionBar.add(modeLabel, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UIUtils.createPrimaryButton("Add Doctor");
        JButton updateBtn = UIUtils.createNavyButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear Form");

        addBtn.addActionListener(e -> addDoctor());
        updateBtn.addActionListener(e -> updateDoctor());
        deleteBtn.addActionListener(e -> deleteDoctor());
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);
        actionBar.add(btnRow, BorderLayout.EAST);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 8, 2, 8);
        formCard.add(actionBar, gbc);
        return formCard;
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
            Object currentSpec = specFilterBox.getSelectedItem();
            specFilterBox.removeAllItems();
            specFilterBox.addItem("All Specializations");
            for (String spec : doctorDAO.getAllSpecializations()) {
                specFilterBox.addItem(spec);
            }
            if (currentSpec != null) {
                specFilterBox.setSelectedItem(currentSpec);
            }
            loadTable(doctorDAO.getAllDoctors());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error loading doctors: " + ex.getMessage());
        }
    }

    private void applyFilters() {
        String selectedSpec = (String) specFilterBox.getSelectedItem();
        if (selectedSpec == null || "All Specializations".equals(selectedSpec)) {
            searchDoctors();
            return;
        }
        try {
            loadTable(doctorDAO.getDoctorsBySpecialization(selectedSpec));
        } catch (SQLException ex) {
            UIUtils.showError(this, "Filter failed: " + ex.getMessage());
        }
    }

    private void loadTable(ArrayList<Doctor> doctors) {
        tableModel.setRowCount(0);
        for (Doctor d : doctors) {
            tableModel.addRow(new Object[]{
                    d.getId(), d.getName(), d.getSpecialization(), d.getPhone(),
                    String.format("%.2f", d.getConsultationFee())
            });
        }
    }

    private void addDoctor() {
        try {
            Doctor doctor = buildDoctorFromForm(false);
            if (doctorDAO.addDoctor(doctor)) {
                UIUtils.showSuccess(this, "Doctor added! Generated ID: #" + doctor.getId());
                clearForm();
                refreshData();
            }
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Please enter a valid numeric consultation fee.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while adding doctor: " + ex.getMessage());
        }
    }

    private void updateDoctor() {
        if (selectedDoctorId == null) {
            UIUtils.showError(this, "Select a doctor row from the table first.");
            return;
        }
        try {
            Doctor doctor = buildDoctorFromForm(true);
            if (doctorDAO.updateDoctor(doctor)) {
                UIUtils.showSuccess(this, "Doctor #" + doctor.getId() + " updated.");
                clearForm();
                refreshData();
            }
        } catch (NumberFormatException ex) {
            UIUtils.showError(this, "Please enter a valid numeric consultation fee.");
        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while updating doctor: " + ex.getMessage());
        }
    }

    private void deleteDoctor() {
        if (selectedDoctorId == null) {
            UIUtils.showError(this, "Select a doctor row from the table first.");
            return;
        }
        if (!UIUtils.confirm(this, "Delete Doctor #" + selectedDoctorId + "? Related appointments will also be removed.")) {
            return;
        }
        try {
            if (doctorDAO.deleteDoctor(selectedDoctorId)) {
                UIUtils.showSuccess(this, "Doctor deleted.");
                clearForm();
                refreshData();
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error while deleting doctor: " + ex.getMessage());
        }
    }

    private void searchDoctors() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshData();
            return;
        }
        try {
            ArrayList<Doctor> results = query.matches("\\d+")
                    ? doctorDAO.searchDoctors(Integer.parseInt(query))
                    : doctorDAO.searchDoctors(query);
            loadTable(results);
        } catch (SQLException ex) {
            UIUtils.showError(this, "Search failed: " + ex.getMessage());
        }
    }

    private Doctor buildDoctorFromForm(boolean includeId) {
        double fee = Double.parseDouble(feeField.getText().trim());
        Doctor d = new Doctor(
                nameField.getText(),
                specializationField.getText(),
                phoneField.getText(),
                fee
        );
        if (includeId && selectedDoctorId != null) {
            d.setId(selectedDoctorId);
        }
        return d;
    }

    private void populateFormFromSelection() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedDoctorId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        modeLabel.setText("Editing Doctor #" + selectedDoctorId);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        specializationField.setText(tableModel.getValueAt(row, 2).toString());
        phoneField.setText(tableModel.getValueAt(row, 3).toString());
        feeField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void clearForm() {
        selectedDoctorId = null;
        modeLabel.setText("Adding New Doctor");
        nameField.setText("");
        specializationField.setText("");
        phoneField.setText("");
        feeField.setText("");
        doctorTable.clearSelection();
    }
}
