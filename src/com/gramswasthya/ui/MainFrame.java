package com.gramswasthya.ui;

import java.awt.CardLayout;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import com.gramswasthya.ui.custom.LandingView; // <-- CRITICAL FIX: Explicitly import LandingView
import com.gramswasthya.ui.ReceptionistView; // Existing import
import com.gramswasthya.ui.DoctorView; // Existing import
import com.gramswasthya.ui.custom.LandingView; // Re-added the needed import

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel mainCardPanel;
    private CardLayout cardLayout;
    
    // We declare these here to control their state and navigation
    private DoctorView doctorView;
    private ReceptionistView receptionistView; // Keep reference to ReceptionistView

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    MainFrame frame = new MainFrame();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public MainFrame() {
        setTitle("GramSwasthya Clinic Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Set the correct window size 
        setBounds(100, 100, 950, 650); 
        
        // Remove the default Java menu bar
        setJMenuBar(null); 

        // --- CardLayout Setup ---
        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);
        
        // --- Create your Views (Panels) ---
        LandingView landingView = new LandingView(); // NEW: Landing Page
        receptionistView = new ReceptionistView(); // Initialize the class variable
        doctorView = new DoctorView(); 

        // --- Add the panels to the stack ---
        mainCardPanel.add(landingView, "LANDING_VIEW");
        mainCardPanel.add(receptionistView, "RECEPTIONIST_VIEW");
        mainCardPanel.add(doctorView, "DOCTOR_VIEW");

        // Add the main panel to the frame
        add(mainCardPanel);
        
        // Show the landing view first by default
        cardLayout.show(mainCardPanel, "LANDING_VIEW");
    }
    
    /**
     * Public method to switch views, called by the LandingView/Navigation.
     */
    public void showView(String viewName) {
        if (viewName.equals("DOCTOR_VIEW")) {
            // ESSENTIAL LOGIC: Refresh data and start server ONLY when going to Doctor View
            doctorView.refreshPatientList(); 
            doctorView.startServer();      
        }
        cardLayout.show(mainCardPanel, viewName);
    }
    
    /**
     * Public method to set the active tab in the ReceptionistView.
     * Tab 0: Registration, Tab 1: Search
     */
    public void setReceptionistTab(int index) {
        receptionistView.setTab(index);
    }
}
