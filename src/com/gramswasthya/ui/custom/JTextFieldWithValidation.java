package com.gramswasthya.ui.custom;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.Toolkit;

public class JTextFieldWithValidation extends JTextField {
    private static final long serialVersionUID = 1L;
    
    // --- Validation Types ---
    public static final int TYPE_LETTERS_ONLY = 1;
    public static final int TYPE_NUMBERS_ONLY = 2;
    public static final int TYPE_DATE_AUTO_FORMAT = 3;
    
    public JTextFieldWithValidation(int validationType, int columns) {
        super(columns);
        // Apply the custom DocumentFilter based on the required type
        PlainDocument doc = (PlainDocument) this.getDocument();
        
        switch (validationType) {
            case TYPE_LETTERS_ONLY:
                doc.setDocumentFilter(new LetterFilter());
                break;
            case TYPE_NUMBERS_ONLY:
                doc.setDocumentFilter(new NumberFilter());
                break;
            case TYPE_DATE_AUTO_FORMAT:
                doc.setDocumentFilter(new DateFormatFilter());
                this.setToolTipText("Format: YYYY-MM-DD (e.g., 2025-11-04)");
                break;
        }
    }

    // *** 1. LETTERS ONLY FILTER (Names) ***
    private static class LetterFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string == null) return;
            // Allow letters, spaces, and hyphens (common in names)
            if (string.matches("[a-zA-Z\\s\\-]*")) {
                super.insertString(fb, offset, string, attr);
            } else {
                Toolkit.getDefaultToolkit().beep(); // Provides a subtle error sound
            }
        }
        
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) return;
            if (text.matches("[a-zA-Z\\s\\-]*")) {
                super.replace(fb, offset, length, text, attrs);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }
    
    // *** 2. NUMBERS ONLY FILTER (Age) ***
    private static class NumberFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string == null) return;
            // Allow only numbers
            if (string.matches("[0-9]+")) {
                super.insertString(fb, offset, string, attr);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
        
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) return;
            if (text.matches("[0-9]+")) {
                super.replace(fb, offset, length, text, attrs);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }
    
    // *** 3. DATE AUTO-FORMAT FILTER (YYYY-MM-DD) ***
    private static class DateFormatFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + text + currentText.substring(offset + length);

            // Total length constraint (YYYY-MM-DD is 10 characters)
            if (newText.length() > 10) {
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            
            // Check if input is a number
            if (text != null && !text.matches("[0-9]*")) {
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            
            // Auto-insert dashes only if inserting a number at the correct positions (4 and 7)
            if (text != null && text.matches("[0-9]")) {
                String potentialText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
                
                if (potentialText.length() == 4 || potentialText.length() == 7) {
                    text += "-"; // Append dash after YYYY and MM
                }
            }

            // Final insertion
            super.replace(fb, offset, length, text, attrs);
        }
    }
}
