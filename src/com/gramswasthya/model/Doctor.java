package com.gramswasthya.model;

public class Doctor extends Person {

    private static final long serialVersionUID = 1L; // Add this for the warning

    private String doctorID;
    private String specialization;

    public Doctor(String name, int age, String gender, String doctorID, String specialization) {
        super(name, age, gender);
        this.doctorID = doctorID;
        this.specialization = specialization;
    }

    @Override
    public String getDetails() {
        return "Doctor ID: " + doctorID + ", Name: Dr. " + name + ", Specialization: " + specialization;
    }

    // --- Getters and Setters ---
    
    public String getDoctorID() {
        return doctorID;
    }

    public void setDoctorID(String doctorID) {
        this.doctorID = doctorID;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}