package components;

import dao.AppointmentDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Patient;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Dialog displaying live notifications generated from MySQL records
 * (upcoming appointments, recent patients, and cancelled appointments).
 */
public class NotificationDialog extends JDialog {

    public NotificationDialog(Window owner) {
        super(owner, "Hospital Notifications", ModalityType.APPLICATION_MODAL);
        setSize(520, 420);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(Color.WHITE);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel header = new JLabel("Live Activity & Alerts");
        header.setFont(UIUtils.FONT_SUBTITLE);
        header.setForeground(UIUtils.TEXT_DARK);
        add(header, BorderLayout.NORTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        loadNotifications(listModel);

        JList<String> list = new JList<>(listModel);
        list.setFont(UIUtils.FONT_REGULAR);
        list.setForeground(UIUtils.TEXT_DARK);
        list.setFixedCellHeight(34);
        list.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_LIGHT, 1));
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setBackground(Color.WHITE);
        JButton closeBtn = UIUtils.createNavyButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void loadNotifications(DefaultListModel<String> model) {
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        PatientDAO patientDAO = new PatientDAO();

        try {
            ArrayList<Appointment> upcoming = appointmentDAO.getAppointmentsByFilter("Upcoming", "");
            for (Appointment a : upcoming) {
                model.addElement("[Upcoming] Appt #" + a.getAppointmentId() + " - "
                        + a.getPatientName() + " with " + a.getDoctorName()
                        + " (" + a.getAppointmentDate() + " " + a.getAppointmentTime() + ")");
            }

            ArrayList<Patient> recentPatients = patientDAO.getRecentPatients(5);
            for (Patient p : recentPatients) {
                model.addElement("[New Patient] #" + p.getId() + " " + p.getName()
                        + " (" + p.getDisease() + ")");
            }

            ArrayList<Appointment> cancelled = appointmentDAO.getAppointmentsByFilter("Cancelled", "");
            for (Appointment a : cancelled) {
                model.addElement("[Cancelled] Appt #" + a.getAppointmentId() + " - "
                        + a.getPatientName() + " (" + a.getAppointmentDate() + ")");
            }

            if (model.isEmpty()) {
                model.addElement("No notifications yet. Add patients or book appointments to see alerts.");
            }
        } catch (SQLException ex) {
            model.addElement("Could not load notifications: " + ex.getMessage());
        }
    }
}
