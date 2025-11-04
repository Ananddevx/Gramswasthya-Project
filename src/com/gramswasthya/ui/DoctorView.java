package com.gramswasthya.ui;

// Imports for our logic
import com.gramswasthya.data.DataManager;
import com.gramswasthya.data.DataPersistenceException;
import com.gramswasthya.data.IClinicManager;
import com.gramswasthya.model.Patient;
import com.gramswasthya.model.Appointment; 
import com.gramswasthya.net.NotificationServer;

// Imports for the new UI
import com.gramswasthya.ui.custom.GradientButton;
import com.gramswasthya.ui.custom.RoundedPanel;
import com.gramswasthya.ui.custom.JDateChooser; // NEW: Import JDateChooser

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional; 
import java.util.Date;
import java.text.SimpleDateFormat;
import java.text.ParseException;

public class DoctorView extends JPanel {

    private static final long serialVersionUID = 1L;

    // --- Data ---
    private IClinicManager dataManager;
    private Patient selectedPatient;
    
    // Updated Time Slots as requested (using 24hr format for code, 12hr display for selection)
    private final String[] TIME_SLOTS_DISPLAY = {
        "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM", 
        "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM"
    };

    // --- UI Components ---
    private JComboBox<Patient> patientDropdown;
    private JTextArea historyArea;
    private GradientButton updateBtn;
    private JTextArea notifArea;
    
    // Replaced JTextFields with custom components:
    private JDateChooser dateChooser; // Custom Date Chooser
    private JComboBox<String> timeSlotDropdown; // Dropdown for standardized times
    private JTextField doctorIDField; 

    private boolean isServerStarted = false;

    public DoctorView() {
        this.dataManager = new DataManager();
        setBackground(new Color(245, 245, 247));
        setLayout(null); 

        // ------- TOP BAR ------- (unchanged)
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBounds(0, 0, 950, 60);
        topBar.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("GramSwasthya Clinic Management");
        title.setFont(new Font("SF Pro Display", Font.BOLD, 22));
        topBar.add(title);
        topBar.add(Box.createHorizontalStrut(20));
        add(topBar);

        // ------- PATIENT SELECTOR CARD -------
        RoundedPanel selectorCard = new RoundedPanel(20);
        selectorCard.setBackground(Color.WHITE);
        selectorCard.setBounds(50, 80, 850, 100);
        selectorCard.setLayout(null);
        
        // Doctor ID Field
        JLabel doctorLbl = new JLabel("Your Doctor ID:");
        doctorLbl.setFont(new Font("SF Pro Display", Font.BOLD, 14));
        doctorLbl.setBounds(30, 10, 150, 30);
        selectorCard.add(doctorLbl);
        doctorIDField = new JTextField("D-101");
        doctorIDField.setBounds(30, 40, 100, 30);
        selectorCard.add(doctorIDField);

        // Patient Selector
        JLabel selectLbl = new JLabel("Select Patient");
        selectLbl.setFont(new Font("SF Pro Display", Font.BOLD, 18));
        selectLbl.setBounds(200, 10, 200, 30);
        selectorCard.add(selectLbl);

        patientDropdown = new JComboBox<>();
        patientDropdown.setBounds(200, 40, 300, 35);
        
        // Renderer component remains the same
        patientDropdown.setRenderer(new DefaultListCellRenderer() {
             @Override
             public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                 super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                 if (value == null) { setText("Select Patient..."); } 
                 else if (value instanceof Patient) { setText(((Patient) value).toString()); }
                 return this;
             }
         });
        selectorCard.add(patientDropdown);
        add(selectorCard);

        // ------- MEDICAL HISTORY CARD -------
        RoundedPanel historyCard = new RoundedPanel(20);
        historyCard.setBackground(Color.WHITE);
        historyCard.setBounds(50, 200, 850, 270);
        historyCard.setLayout(null);
        
        // Medical Notes Area
        JLabel historyLbl = new JLabel("Advice & Medical Notes (New Entry)");
        historyLbl.setFont(new Font("SF Pro Display", Font.BOLD, 18));
        historyLbl.setBounds(30, 10, 350, 30);
        historyCard.add(historyLbl);
        
        historyArea = new JTextArea();
        historyArea.setFont(new Font("SF Pro Text", Font.PLAIN, 15));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBounds(30, 50, 790, 150);
        historyCard.add(scrollPane);
        
        // NEW: Date Chooser and Time Slot Dropdown
        JLabel checkupLbl = new JLabel("Next Checkup Date:");
        checkupLbl.setBounds(30, 215, 150, 20);
        historyCard.add(checkupLbl);
        
        dateChooser = new JDateChooser(); // Use new custom component
        dateChooser.setBounds(180, 210, 150, 30);
        historyCard.add(dateChooser);
        
        JLabel slotLbl = new JLabel("Time Slot:");
        slotLbl.setBounds(350, 215, 100, 20);
        historyCard.add(slotLbl);

        timeSlotDropdown = new JComboBox<>(TIME_SLOTS_DISPLAY); // Use standardized slots
        timeSlotDropdown.setBounds(430, 210, 100, 30);
        historyCard.add(timeSlotDropdown);
        
        add(historyCard);

        // ------- UPDATE BUTTON -------
        updateBtn = new GradientButton("Record Appointment & Update History");
        updateBtn.setBounds(250, 490, 450, 50);
        add(updateBtn);

        // ------- NOTIFICATIONS (Same as before) -------
        RoundedPanel notifCard = new RoundedPanel(20);
        notifCard.setBackground(new Color(255, 255, 255));
        notifCard.setBounds(50, 550, 850, 60);
        notifCard.setLayout(null);
        
        JLabel notifLbl = new JLabel("Internal Notifications:");
        notifLbl.setFont(new Font("SF Pro Display", Font.BOLD, 14));
        notifLbl.setBounds(20, 5, 200, 20);
        notifCard.add(notifLbl);
        
        notifArea = new JTextArea("Notification Server starting...");
        notifArea.setEditable(false);
        notifArea.setOpaque(false);
        notifArea.setFont(new Font("SF Pro Text", Font.PLAIN, 13));
        notifArea.setBounds(20, 25, 800, 30);
        notifCard.add(notifArea);
        add(notifCard);

        // --- Load Patient Data ---
        refreshPatientList();

        // --- Event Listeners ---
        patientDropdown.addActionListener(e -> {
            selectedPatient = (Patient) patientDropdown.getSelectedItem();
            if (selectedPatient != null) {
                historyArea.setText(selectedPatient.getMedicalHistory());
            } else {
                historyArea.setText("");
            }
        });

        updateBtn.addActionListener(e -> {
            if (selectedPatient == null) {
                JOptionPane.showMessageDialog(this, "Please select a patient first.");
                return;
            }
            // Date Validation using the Optional return type
            Optional<String> date = dateChooser.getSelectedDate();
            if (date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a valid Next Checkup Date.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String adviceNotes = historyArea.getText();
            String dateString = date.get(); // yyyy-MM-dd
            String timeDisplayString = (String) timeSlotDropdown.getSelectedItem(); // HH:MM AM/PM
            String doctorId = doctorIDField.getText().trim();
            
            // 1. Convert Display Time (09:00 AM) to Code Time (09:00) 
            String time24hrString = convertTimeTo24HourFormat(timeDisplayString); 
            
            // 2. Combine selected date and time slot into a single LocalDateTime object
            LocalDateTime nextCheckupDate;
            try {
                String dateTimeString = dateString + " " + time24hrString; // e.g., "2026-01-01 14:00"
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                nextCheckupDate = LocalDateTime.parse(dateTimeString, formatter);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error processing date/time slots. Please check the format.", "Internal Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 3. Create NEW Appointment object (Visit time is auto-saved in Appointment constructor)
            Appointment newAppointment = new Appointment(
                selectedPatient.getPatientID(), 
                doctorId, 
                adviceNotes, 
                nextCheckupDate
            );

            try {
                // 4. Add the Appointment (saves to appointments.dat) 
                dataManager.addAppointment(newAppointment); 
                
                // 5. Update the overall medicalHistory field in Patient (using StringBuilder - Unit 3)
                StringBuilder newHistory = new StringBuilder(selectedPatient.getMedicalHistory());
                if (!newHistory.toString().isEmpty()) {
                    newHistory.append("\n\n--- New Entry (").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append(") --- \n");
                }
                newHistory.append(adviceNotes);
                selectedPatient.setMedicalHistory(newHistory.toString());
                
                // 6. Save ALL Data (saves patient object and updated history)
                ((DataManager) dataManager).saveAllData(); 
                
                JOptionPane.showMessageDialog(this, "Appointment recorded and history updated! Visit Time: (Auto-saved)", "Success", JOptionPane.INFORMATION_MESSAGE);
                historyArea.setText(""); // Clear area after successful entry
                dateChooser.setText("Select Date..."); // Reset date picker text
                
            } catch (DataPersistenceException ex) {
                JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage());
            } 
        });
    } 
    
    // Helper method to convert AM/PM display string to 24-hour format string (09:00, 17:00)
    private String convertTimeTo24HourFormat(String displayTime) {
        // Use SimpleDateFormat to handle AM/PM conversion robustly
        try {
            // Define format used for parsing the input (e.g., "01:00 PM")
            SimpleDateFormat parseFormat = new SimpleDateFormat("hh:mm a");
            // Define format for the output (24-hour, e.g., "13:00")
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm");
            
            Date date = parseFormat.parse(displayTime);
            return outputFormat.format(date);
        } catch (ParseException e) {
            // Should not happen with standardized slots, but serves as a failsafe
            System.err.println("Time conversion failed for: " + displayTime);
            return displayTime.substring(0, 5); // Fallback to return the first 5 characters (HH:MM)
        }
    }
    
    // --- Helper Method to refresh the list (unchanged) ---
    public void refreshPatientList() {
        this.dataManager = new DataManager();
        List<Patient> patients = dataManager.getAllPatients();
        
        patientDropdown.removeAllItems();
        patientDropdown.addItem(null); 
        for (Patient p : patients) {
            patientDropdown.addItem(p);
        }
    }

    // --- This new method starts the server (unchanged) ---
    public void startServer() {
        if (!isServerStarted) {
            NotificationServer server = new NotificationServer(notifArea);
            Thread serverThread = new Thread(server);
            serverThread.setDaemon(true); 
            serverThread.start();
            isServerStarted = true; 
        }
    }
}
