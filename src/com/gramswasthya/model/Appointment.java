package com.gramswasthya.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String patientID;
    private String doctorID;
    private LocalDateTime visitDateTime; // Will be set automatically
    private String adviceNotes;
    private LocalDateTime nextCheckupDate; 

    // Constructor: visitDateTime is NOT passed; it is generated instantly.
    public Appointment(String patientID, String doctorID, String adviceNotes, LocalDateTime nextCheckupDate) {
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.visitDateTime = LocalDateTime.now(); // *** CRITICAL FIX: Auto-save current time ***
        this.adviceNotes = adviceNotes;
        this.nextCheckupDate = nextCheckupDate;
    }

    // --- Getters (needed for display) ---
    public String getPatientID() { return patientID; }
    public String getDoctorID() { return doctorID; }
    public LocalDateTime getVisitDateTime() { return visitDateTime; }
    public String getAdviceNotes() { return adviceNotes; }
    public LocalDateTime getNextCheckupDate() { return nextCheckupDate; }
}
