package com.gramswasthya.ui;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Optional; // Use Optional for cleaner return value

public class JCalendarButton extends JButton {
    private static final long serialVersionUID = 1L;
    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

    public JCalendarButton() {
        setText("Select Date");
        setToolTipText("Click to select the Next Checkup Date (YYYY-MM-DD)");
        
        // Use a simple date picker logic (since JCalendar is an external library)
        this.addActionListener(e -> {
            String initialDate = formatter.format(new Date());
            String dateInput = JOptionPane.showInputDialog(this, 
                "Enter Next Checkup Date (YYYY-MM-DD):", 
                "Date Picker", 
                JOptionPane.PLAIN_MESSAGE, 
                null, 
                null, 
                initialDate).toString();

            if (dateInput != null) {
                try {
                    // Validate format
                    Date parsedDate = formatter.parse(dateInput);
                    this.setText(formatter.format(parsedDate));
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
    
    // Getter to retrieve the selected date string
    public Optional<String> getSelectedDate() {
        try {
            formatter.parse(this.getText()); // Check if it's a valid date string
            return Optional.of(this.getText());
        } catch (ParseException e) {
            return Optional.empty(); // Return empty if the default "Select Date" is present or invalid
        }
    }
}
