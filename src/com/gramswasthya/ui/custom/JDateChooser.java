package com.gramswasthya.ui.custom;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional;
import java.time.LocalDate;
import java.text.ParseException;

public class JDateChooser extends JButton {
    private static final long serialVersionUID = 1L;
    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    private String selectedDate = "";

    public JDateChooser() {
        this.setText("Select Date...");
        this.setFont(new Font("SF Pro Display", Font.PLAIN, 14));
        
        // Use an ActionListener to prompt the user to simulate calendar selection
        this.addActionListener(e -> {
            // Get today's date for an initial value
            String initialDate = formatter.format(Date.from(LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));
            
            // Show an input box to SIMULATE a calendar selection, emphasizing the required format
            String dateInput = JOptionPane.showInputDialog(this, 
                "Enter Next Checkup Date (YYYY-MM-DD):\n" +
                "Example: " + initialDate, 
                "Calendar Picker (Simulated)", 
                JOptionPane.PLAIN_MESSAGE);

            if (dateInput != null && !dateInput.trim().isEmpty()) {
                try {
                    // We parse to validate the YYYY-MM-DD format
                    Date parsedDate = formatter.parse(dateInput);
                    this.selectedDate = formatter.format(parsedDate);
                    this.setText(this.selectedDate);
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
    
    // Getter to retrieve the selected date string
    public Optional<String> getSelectedDate() {
        try {
            // Check if the selected date matches the format required
            if (selectedDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                 formatter.parse(this.selectedDate);
                 return Optional.of(this.selectedDate);
            }
            return Optional.empty();
        } catch (ParseException e) {
            return Optional.empty(); 
        }
    }
}
