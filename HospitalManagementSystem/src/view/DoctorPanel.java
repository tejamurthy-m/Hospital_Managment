package view;

import components.UIStyle;
import dao.DoctorDAO;
import model.Doctor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Module 4: Doctor Management Panel (CRUD + Search).
 */
public class DoctorPanel extends JPanel {

    private final JTextField idField = UIStyle.createTextField();
    private final JTextField nameField = UIStyle.createTextField();
    private final JTextField specializationField = UIStyle.createTextField();
    private final JTextField phoneField = UIStyle.createTextField();
    private final JTextField feeField = UIStyle.createTextField();
    private final JTextField searchField = UIStyle.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public DoctorPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(UIStyle.BG_LIGHT);

        JLabel title = new JLabel("Doctor Management");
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

        JPanel fieldsGrid = new JPanel(new GridLayout(1, 5, 12, 10));
        fieldsGrid.setBackground(UIStyle.WHITE);
        fieldsGrid.add(labeled("Doctor ID (Auto)", idField));
        fieldsGrid.add(labeled("Doctor Name *", nameField));
        fieldsGrid.add(labeled("Specialization *", specializationField));
        fieldsGrid.add(labeled("Phone (10 digits) *", phoneField));
        fieldsGrid.add(labeled("Consultation Fee (Rs.) *", feeField));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(UIStyle.WHITE);
        JButton addBtn = UIStyle.createButton("Add Doctor", UIStyle.TEAL);
        JButton updateBtn = UIStyle.createButton("Update", UIStyle.LIGHT_BLUE);
        JButton deleteBtn = UIStyle.createButton("Delete", UIStyle.DANGER);
        JButton clearBtn = UIStyle.createButton("Clear", UIStyle.TEXT_MUTED);
        btnRow.add(addBtn);
        btnRow.add(updateBtn);
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);

        formCard.add(fieldsGrid, BorderLayout.CENTER);
        formCard.add(btnRow, BorderLayout.SOUTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Doctor Name", "Specialization", "Phone", "Consultation Fee (Rs.)"}, 0) {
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

        addBtn.addActionListener(e -> addDoctor());
        updateBtn.addActionListener(e -> updateDoctor());
        deleteBtn.addActionListener(e -> deleteDoctor());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> searchDoctors());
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
            loadRows(doctorDAO.getAllDoctors());
        } catch (SQLException ex) {
            showError("Failed to load doctors: " + ex.getMessage());
        }
    }

    private void searchDoctors() {
        try {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                refreshTable();
            } else {
                loadRows(doctorDAO.searchDoctors(keyword));
            }
        } catch (SQLException ex) {
            showError("Search failed: " + ex.getMessage());
        }
    }

    private void loadRows(ArrayList<Doctor> doctors) {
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
            Doctor d = buildDoctorFromForm(0);
            doctorDAO.addDoctor(d);
            JOptionPane.showMessageDialog(this, "Doctor added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void updateDoctor() {
        if (idField.getText().trim().isEmpty()) {
            showWarning("Please select a doctor from the table to update.");
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            Doctor d = buildDoctorFromForm(id);
            doctorDAO.updateDoctor(d);
            JOptionPane.showMessageDialog(this, "Doctor updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void deleteDoctor() {
        if (idField.getText().trim().isEmpty()) {
            showWarning("Please select a doctor from the table to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected doctor record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int id = Integer.parseInt(idField.getText().trim());
            doctorDAO.deleteDoctor(id);
            JOptionPane.showMessageDialog(this, "Doctor deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        } catch (SQLException ex) {
            showError("Cannot delete doctor (may have linked appointments): " + ex.getMessage());
        }
    }

    private Doctor buildDoctorFromForm(int id) {
        double fee;
        try {
            fee = Double.parseDouble(feeField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Consultation fee must be a valid number.");
        }
        return new Doctor(
                id,
                nameField.getText(),
                specializationField.getText(),
                phoneField.getText(),
                fee
        );
    }

    private void populateFormFromRow(int row) {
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
        table.clearSelection();
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
