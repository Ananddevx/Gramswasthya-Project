package com.gramswasthya.ui;

// Imports for logic and models
import com.gramswasthya.data.DataPersistenceException;
import com.gramswasthya.data.IClinicManager;
import com.gramswasthya.data.DataManager;
import com.gramswasthya.model.Patient;
import com.gramswasthya.model.Appointment; 

// Imports for the new UI and Java Utilities
import com.gramswasthya.ui.custom.GradientButton;
import com.gramswasthya.ui.custom.RoundedPanel;
import com.gramswasthya.ui.custom.SegmentedButton;
import com.gramswasthya.ui.custom.JTextFieldWithValidation; // CRITICAL: For input rules

import javax.swing.*;
import java.awt.*;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.time.format.DateTimeFormatter;
import java.util.Map.Entry;

public class ReceptionistView extends JPanel {

    private static final long serialVersionUID = 1L;

    // --- UI Components ---
    private JTabbedPane tabbedPane;
    // Registration components
    private JTextField firstNameField, surnameField, ageField; 
    private SegmentedButton male, female, other;
    private ButtonGroup genderGroup;
    private GradientButton saveBtn;
    private JButton notifyBtn;
    private JButton shiftBtn; 
    
    // Search panel components
    private JTextField searchIDField;
    private JTextArea searchResultsArea;


    // --- Data Management ---
    private IClinicManager dataManager;

    public ReceptionistView() {
        // --- Get DataManager Instance ---
        this.dataManager = new DataManager();

        // --- Panel Setup ---
        setBackground(new Color(245, 245, 247));
        setLayout(new BorderLayout());

        // ---------------- TOP BAR (NORTH) -------------------
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topBar.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("GramSwasthya Clinic Management");
        title.setFont(new Font("SF Pro Display", Font.BOLD, 22));
        topBar.add(title);
        
        shiftBtn = new JButton("View Doctor Shifts");
        shiftBtn.addActionListener(e -> displayDoctorShifts()); 
        topBar.add(shiftBtn);
        
        add(topBar, BorderLayout.NORTH);

        // ---------------- MAIN CONTENT (CENTER) - JTabbedPane -------------------
        tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("New Patient Registration", createRegistrationPanel());
        // Search field uses a regular JTextField here, as P-xxxxx ID format is unique
        tabbedPane.addTab("Search Patient & History", createPatientSearchPanel()); 
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    // ******************************************************
    // *** 1. METHOD TO CREATE THE REGISTRATION PANEL (UPDATED FIELDS) ***
    // ******************************************************
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel cardWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        cardWrapper.setOpaque(false);
        
        RoundedPanel card = new RoundedPanel(25);
        card.setBackground(Color.WHITE);
        card.setLayout(null);
        card.setPreferredSize(new Dimension(750, 450)); 
        cardWrapper.add(card);

        JLabel heading = new JLabel("Add Patient");
        heading.setFont(new Font("SF Pro Display", Font.BOLD, 28));
        heading.setBounds(40, 20, 300, 40);
        card.add(heading);
        
        // First Name - LETTERS ONLY
        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setBounds(40, 80, 200, 20);
        card.add(firstNameLabel);
        firstNameField = new JTextFieldWithValidation(JTextFieldWithValidation.TYPE_LETTERS_ONLY, 20); // VALIDATED
        firstNameField.setBounds(40, 110, 300, 40);
        card.add(firstNameField);

        // Surname - LETTERS ONLY
        JLabel surnameLabel = new JLabel("Surname");
        surnameLabel.setBounds(380, 80, 200, 20);
        card.add(surnameLabel);
        surnameField = new JTextFieldWithValidation(JTextFieldWithValidation.TYPE_LETTERS_ONLY, 20); // VALIDATED
        surnameField.setBounds(380, 110, 300, 40);
        card.add(surnameField);

        // Age - NUMBERS ONLY
        JLabel ageLabel = new JLabel("Age");
        ageLabel.setBounds(40, 170, 200, 20);
        card.add(ageLabel);
        ageField = new JTextFieldWithValidation(JTextFieldWithValidation.TYPE_NUMBERS_ONLY, 20); // VALIDATED
        ageField.setBounds(40, 200, 300, 40);
        card.add(ageField);

        // Gender Buttons (unchanged)
        male = new SegmentedButton("Male");
        female = new SegmentedButton("Female");
        other = new SegmentedButton("Other");
        male.setBounds(40, 260, 100, 40);
        female.setBounds(150, 260, 100, 40);
        other.setBounds(260, 260, 100, 40);
        male.setSelected(true);
        
        genderGroup = new ButtonGroup();
        genderGroup.add(male);
        genderGroup.add(female);
        genderGroup.add(other);
        card.add(male);
        card.add(female);
        card.add(other);

        // Save Patient Button (unchanged)
        saveBtn = new GradientButton("Save Patient");
        saveBtn.setBounds(40, 350, 300, 50);
        card.add(saveBtn);

        // Notify Doctor Button (unchanged)
        notifyBtn = new JButton(" Notify Doctor");
        notifyBtn.setBounds(380, 350, 300, 50);
        notifyBtn.setFocusPainted(false);
        notifyBtn.setFont(new Font("SF Pro Display", Font.PLAIN, 16));
        notifyBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        notifyBtn.setBackground(new Color(250, 250, 250));
        card.add(notifyBtn);
        
        panel.add(cardWrapper, BorderLayout.CENTER);
        
        // --- Action Listeners (Validation now enforced at input level) ---
        saveBtn.addActionListener(e -> { 
             try {
                // 1. Get data from UI
                String firstName = firstNameField.getText().trim();
                String lastName = surnameField.getText().trim();
                String fullName = firstName + " " + lastName; 
                
                // Final validation check for required fields before parsing age
                if (firstName.isEmpty() || ageField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Please enter First Name and Age.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                int age = Integer.parseInt(ageField.getText());
                
                String gender = "Other";
                if (male.isSelected()) { gender = "Male"; } 
                else if (female.isSelected()) { gender = "Female"; }

                // 2. Generate ID
                String patientID = "P-" + UUID.randomUUID().toString().substring(0, 5);
                
                // 3. Create Patient object
                Patient newPatient = new Patient(fullName, age, gender, patientID, "");
                
                // 4. Call DataManager to save
                dataManager.addPatient(newPatient);

                // 5. Show success and clear fields
                JOptionPane.showMessageDialog(panel, "Patient saved successfully!\nID: " + patientID);
                firstNameField.setText("");
                surnameField.setText("");
                ageField.setText("");
                male.setSelected(true);

            } catch (NumberFormatException ex) {
                // This catch block is mostly defensive now, as input is restricted to numbers
                JOptionPane.showMessageDialog(panel, "Error: Age must be a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (DataPersistenceException ex) {
                JOptionPane.showMessageDialog(panel, "FATAL ERROR: Could not save data.\n" + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        notifyBtn.addActionListener(e -> { 
             String patientName = firstNameField.getText() + " " + surnameField.getText();
            if (patientName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Enter a patient name first.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try (Socket socket = new Socket("localhost", 9999)) {
                DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                out.writeUTF("Patient " + patientName + " is waiting.");
                JOptionPane.showMessageDialog(panel, "Doctor notified!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(panel, "Could not connect to Doctor's station. Is DoctorView open?", "Network Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        return panel;
    }

    // ******************************************************
    // *** 2. METHOD TO CREATE THE SEARCH PANEL ***
    // ******************************************************
    private JPanel createPatientSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top section for search field
        JPanel searchArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        // Search ID Field - Using a regular JTextField here, as P-xxxxx ID format is unique
        searchIDField = new JTextField(15); 
        
        JButton searchBtn = new GradientButton("Search by ID");
        
        searchArea.add(new JLabel("Enter Patient ID (P-xxxxx):"));
        searchArea.add(searchIDField);
        searchArea.add(searchBtn);
        panel.add(searchArea, BorderLayout.NORTH);

        // Center section for results
        searchResultsArea = new JTextArea("Search results and history will appear here...");
        searchResultsArea.setEditable(false);
        searchResultsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        panel.add(new JScrollPane(searchResultsArea), BorderLayout.CENTER);

        // Action Listener for Search Button (unchanged)
        searchBtn.addActionListener(e -> {
            String id = searchIDField.getText().trim();
            searchResultsArea.setText(""); // Clear previous results

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter a Patient ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Patient patient = dataManager.findPatientById(id);
            List<Appointment> history = dataManager.getPatientHistory(id);

            if (patient == null) {
                searchResultsArea.setText("Error: Patient ID '" + id + "' not found in records.");
            } else {
                // Build the detailed results string using StringBuilder (Unit 3)
                StringBuilder sb = new StringBuilder();
                sb.append("--- PATIENT FOUND ---\n");
                sb.append("Name: ").append(patient.getName()).append("\n");
                // Using getters for proper OOP access
                sb.append("Age/Gender: ").append(patient.getAge()).append(" / ").append(patient.getGender()).append("\n"); 
                sb.append("Current Notes: ").append(patient.getMedicalHistory()).append("\n");
                sb.append("---------------------\n\n");

                if (!history.isEmpty()) {
                    Appointment lastVisit = history.get(history.size() - 1);
                    
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy 'at' hh:mm a");
                    
                    sb.append("--- LAST APPOINTMENT DETAILS ---\n");
                    sb.append("Visit Date & Time: ").append(lastVisit.getVisitDateTime().format(formatter)).append("\n");
                    sb.append("Met Doctor ID: ").append(lastVisit.getDoctorID()).append("\n");
                    sb.append("Advised Notes: \n\t").append(lastVisit.getAdviceNotes().replace("\n", "\n\t")).append("\n");
                    sb.append("Next Checkup: ").append(lastVisit.getNextCheckupDate().format(formatter)).append("\n");
                } else {
                    sb.append("No previous appointment history found.");
                }

                searchResultsArea.setText(sb.toString());
            }
        });

        return panel;
    }
    
    // ******************************************************
    // *** 3. METHOD TO DISPLAY DOCTOR SHIFTS ***
    // ******************************************************
    private void displayDoctorShifts() {
        Map<String, String> shifts = dataManager.getDoctorShifts();
        StringBuilder sb = new StringBuilder("--- DOCTOR SCHEDULES ---\n\n");

        for (Entry<String, String> entry : shifts.entrySet()) {
            sb.append("Doctor ID: ").append(entry.getKey()).append("\n");
            sb.append("Schedule: ").append(entry.getValue()).append("\n");
            sb.append("-----------------------\n");
        }
        
        JTextArea display = new JTextArea(sb.toString(), 15, 30);
        display.setEditable(false);

        JOptionPane.showMessageDialog(this, new JScrollPane(display), 
                                      "Doctor Schedules", JOptionPane.INFORMATION_MESSAGE);
    }
    
    // ******************************************************
    // *** 4. NEW PUBLIC METHOD TO SUPPORT NAVIGATION ***
    // ******************************************************
    public void setTab(int index) {
        if (tabbedPane != null && index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }
}
