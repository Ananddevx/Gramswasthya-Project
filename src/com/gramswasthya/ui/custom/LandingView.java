package com.gramswasthya.ui.custom; // <-- This MUST be the package header

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
// CRITICAL FIX: Explicitly import MainFrame and ReceptionistView to resolve linkage issues
import com.gramswasthya.ui.MainFrame; 
import com.gramswasthya.ui.ReceptionistView; 

public class LandingView extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    // Custom Colors (from specification)
    private static final Color BG_BLACK = Color.BLACK;
    private static final Color PRIMARY_WHITE = Color.WHITE;
    private static final Color SECONDARY_GRAY = new Color(199, 199, 199); // #C7C7C7

    public LandingView() {
        setBackground(BG_BLACK);
        setLayout(new BorderLayout());

        // --- 1. Top Navigation Bar (NORTH) ---
        JPanel navBar = createNavBar();
        this.add(navBar, BorderLayout.NORTH);

        // --- 2. Hero Content (CENTER) ---
        // Use GridBagLayout to center content perfectly in the middle
        JPanel heroPanel = new JPanel(new GridBagLayout());
        heroPanel.setOpaque(false);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // A. BIG BOLD TITLE (120px)
        JLabel titleLabel = new JLabel("GRAMSWASTHYA");
        titleLabel.setFont(new Font("SF Pro Display", Font.BOLD, 100)); // Simulating 120px bold font
        titleLabel.setForeground(PRIMARY_WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // B. Subtitle (32px)
        JLabel subtitleLabel = new JLabel("CLINIC MANAGEMENT SYSTEM");
        subtitleLabel.setFont(new Font("SF Pro Display", Font.PLAIN, 32));
        subtitleLabel.setForeground(SECONDARY_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add components to content panel with spacing
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(subtitleLabel);
        
        heroPanel.add(contentPanel); // Add the content to the centered hero panel
        this.add(heroPanel, BorderLayout.CENTER);
    }
    
    // Helper method to create the Navbar
    private JPanel createNavBar() {
        // Use a simple container for the navigation bar
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 60, 30)); 
        navBar.setPreferredSize(new Dimension(950, 90));
        navBar.setBackground(BG_BLACK); 
        
        // --- Navigation Items ---
        String[] menuItems = {"Doctor View", "Receptionist View", "Application"};
        
        for (String item : menuItems) {
            JLabel label = new JLabel(item);
            label.setForeground(PRIMARY_WHITE);
            label.setFont(new Font("SF Pro Display", Font.PLAIN, 18));
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Attach action listener to simulate navigation
            label.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    showDropdown(label, item);
                }
            });
            
            navBar.add(label);
        }
        
        return navBar;
    }
    
    // Helper method to simulate the navigation dropdown
    private void showDropdown(Component invoker, String menuName) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(28, 28, 28)); // Dark Gray Background
        menu.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 20))); // Subtle border

        ActionListener listener = e -> {
            String command = e.getActionCommand();
            // This line is now resolved by the explicit import:
            MainFrame parent = (MainFrame) SwingUtilities.getWindowAncestor(this); 
            
            // Map the command to the CardLayout key
            if (command.contains("Doctor Dashboard") || command.contains("View Patient History") || command.contains("Search Patient & History")) {
                parent.showView("DOCTOR_VIEW");
            } 
            // Handle specific Receptionist actions
            else if (command.contains("Register Patient")) {
                parent.showView("RECEPTIONIST_VIEW");
                parent.setReceptionistTab(0); 
            } else if (command.contains("Search Patient")) {
                parent.showView("RECEPTIONIST_VIEW");
                parent.setReceptionistTab(1); 
            } else if (command.contains("View Doctor Shifts")) {
                parent.showView("RECEPTIONIST_VIEW");
                parent.setReceptionistTab(2); // Assuming you add a third tab for shifts if needed, but for now, navigating to ReceptionistView is sufficient.
                // NOTE: The 'View Doctor Shifts' action is handled via a button *inside* the ReceptionistView, so just navigating there is enough.
            } else if (command.contains("Exit")) {
                System.exit(0);
            }
        };

        // --- Build the menu content based on the nav item clicked ---
        if (menuName.equals("Doctor View")) {
             addMenuItem(menu, "Doctor Dashboard", listener);
             menu.addSeparator();
             addMenuItem(menu, "View Patient History", listener);
             addMenuItem(menu, "Search Patient & History", listener);
        } else if (menuName.equals("Receptionist View")) {
             addMenuItem(menu, "Register Patient", listener);
             addMenuItem(menu, "Search Patient & History", listener);
             menu.addSeparator();
             addMenuItem(menu, "View Doctor Shifts", listener);
        } else if (menuName.equals("Application")) {
             addMenuItem(menu, "Settings", listener);
             addMenuItem(menu, "About Application", listener);
             menu.addSeparator();
             addMenuItem(menu, "Exit", listener);
        }

        // Show the popup near the center of the label
        menu.show(invoker, invoker.getWidth() / 2 - menu.getPreferredSize().width / 2, invoker.getHeight());
    }
    
    // Helper to create and style JMenuItems
    private void addMenuItem(JPopupMenu menu, String text, ActionListener listener) {
        JMenuItem item = new JMenuItem(text);
        item.addActionListener(listener);
        item.setBackground(new Color(28, 28, 28));
        item.setForeground(PRIMARY_WHITE);
        item.setFont(new Font("SF Pro Display", Font.PLAIN, 16));
        item.setPreferredSize(new Dimension(200, 30));
        menu.add(item);
    }
}