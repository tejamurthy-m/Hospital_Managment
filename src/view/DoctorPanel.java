package view;

import components.UIUtils;
import dao.DoctorDAO;
import model.Doctor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * Module 4: Doctor Management (Add, View, Update, Delete, Search).
 */
public class DoctorPanel extends JPanel {

    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final JTextField idField = UIUtils.createStyledTextField(8);
    private final JTextField nameField = UIUtils.createStyledTextField(18);
    private final JTextField specializationField = UIUtils.createStyledTextField(18);
    private final JTextField phoneField = UIUtils.createStyledTextField(14);
    private final JTextField feeField = UIUtils.createStyledTextField(10);
    private final JTextField searchField = UIUtils.createStyledTextField(20);

    private final DefaultTableModel tableModel;
    private final JTable doctorTable;

    public DoctorPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIUtils.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Header + Search
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Doctor Management");
        title.setFont(UIUtils.FONT_TITLE);
        title.setForeground(UIUtils.TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        JButton searchBtn = UIUtils.createNavyButton("Search");
        JButton resetBtn = UIUtils.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> searchDoctors());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchPanel.add(new JLabel("Search (ID/Name/Spec):"));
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

        gbc.gridy = 0;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Doctor ID (Auto)"), gbc);
        gbc.gridx = 1; formCard.add(idField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Doctor Name *"), gbc);
        gbc.gridx = 3; formCard.add(nameField, gbc);
        gbc.gridx = 4; formCard.add(UIUtils.createFormLabel("Specialization *"), gbc);
        gbc.gridx = 5; formCard.add(specializationField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(UIUtils.createFormLabel("Phone (10 digits) *"), gbc);
        gbc.gridx = 1; formCard.add(phoneField, gbc);
        gbc.gridx = 2; formCard.add(UIUtils.createFormLabel("Consultation Fee (Rs.) *"), gbc);
        gbc.gridx = 3; formCard.add(feeField, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton addBtn = UIUtils.createPrimaryButton("Add Doctor");
        JButton updateBtn = UIUtils.createNavyButton("Update");
        JButton deleteBtn = UIUtils.createDangerButton("Delete");
        JButton clearBtn = UIUtils.createSecondaryButton("Clear");

        addBtn.addActionListener(e -> addDoctor());
        updateBtn.addActionListener(e -> updateDoctor());
        deleteBtn.addActionListener(e -> deleteDoctor());
        clearBtn.addActionListener(e -> clearForm());

        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);

        gbc.gridx = 4;
        gbc.gridwidth = 2;
        formCard.add(btnRow, gbc);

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
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setOpaque(false);
        centerContainer.add(formCard, BorderLayout.NORTH);

        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(new JScrollPane(doctorTable), BorderLayout.CENTER);
        centerContainer.add(tableCard, BorderLayout.CENTER);

        add(centerContainer, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            loadTable(doctorDAO.getAllDoctors());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error loading doctors: " + ex.getMessage());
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
                UIUtils.showSuccess(this, "Doctor added successfully! ID: " + doctor.getId());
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
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Please select a doctor from the table to update.");
            return;
        }
        try {
            Doctor doctor = buildDoctorFromForm(true);
            if (doctorDAO.updateDoctor(doctor)) {
                UIUtils.showSuccess(this, "Doctor updated successfully.");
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
        if (idField.getText().trim().isEmpty()) {
            UIUtils.showError(this, "Please select a doctor from the table to delete.");
            return;
        }
        int id = Integer.parseInt(idField.getText().trim());
        if (!UIUtils.confirm(this, "Delete Doctor #" + id + "? Related appointments will also be removed.")) {
            return;
        }
        try {
            if (doctorDAO.deleteDoctor(id)) {
                UIUtils.showSuccess(this, "Doctor deleted successfully.");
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
            ArrayList<Doctor> results;
            if (query.matches("\\d+")) {
                results = doctorDAO.searchDoctors(Integer.parseInt(query));
            } else {
                results = doctorDAO.searchDoctors(query);
            }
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
        if (includeId) {
            d.setId(Integer.parseInt(idField.getText().trim()));
        }
        return d;
    }

    private void populateFormFromSelection() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        specializationField.setText(tableModel.getValueAt(row, 2).toString());
        phoneField.setText(tableModel.getValueAt(row, 3).toString());
        feeField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        specializationField.setText("");
        phoneField.setText("");
        feeField.setText("");
        doctorTable.clearSelection();
    }
}
