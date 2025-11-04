package com.gramswasthya.model;

public class Patient extends Person {

    // This is the serialVersionUID to prevent warnings
    private static final long serialVersionUID = 5389615510121751333L;

    private String patientID;
    private String medicalHistory;

    // Constructor
    public Patient(String name, int age, String gender, String patientID, String medicalHistory) {
        // 'super()' calls the constructor of the parent class (Person)
        super(name, age, gender);
        this.patientID = patientID;
        this.medicalHistory = medicalHistory;
    }

    // This is the implementation of the abstract method from Person
    @Override
    public String getDetails() {
        return "Patient ID: " + patientID + ", Name: " + name + ", Age: " + age;
    }
    
    // This override allows the JComboBox to display the patient's name
    @Override
    public String toString() {
        return name + " (ID: " + patientID + ")";
    }

    // --- Getters and Setters ---
    
    public String getPatientID() {
        return patientID;
    }

    public void setPatientID(String patientID) {
        this.patientID = patientID;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public String getName() {
        return name;
    }
    
    // This is purely for demonstration (Module 5)
    @Override
    protected void finalize() throws Throwable {
        // This message will print to the Eclipse Console when
        // the Java Garbage Collector cleans up a Patient object.
        System.out.println("Patient object " + this.name + " is being finalized.");
    }
}