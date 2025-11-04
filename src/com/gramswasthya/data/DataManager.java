package com.gramswasthya.data;

import com.gramswasthya.model.Doctor;
import com.gramswasthya.model.Patient;
import com.gramswasthya.model.Appointment; // NEW: Import Appointment

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataManager implements IClinicManager {

    // --- Collections (Module 5) ---
    private List<Patient> patientList;
    private Map<String, Doctor> doctorMap;
    private List<Appointment> appointmentList; // NEW: Appointment List
    private Map<String, String> doctorShifts;  // NEW: Doctor Shifts Map

    // --- File Paths ---
    private final String PATIENT_FILE = "patients.dat";
    private final String DOCTOR_FILE = "doctors.dat";
    private final String APPOINTMENT_FILE = "appointments.dat"; // NEW
    private final String SHIFTS_FILE = "shifts.dat"; // NEW

    // --- Constructor ---
    public DataManager() {
        try {
            loadAllData();
        } catch (DataPersistenceException e) {
            System.out.println("No existing data found, starting fresh.");
            this.patientList = new ArrayList<>();
            this.doctorMap = new HashMap<>();
            this.appointmentList = new ArrayList<>(); // Initialize new list
            
            // Hardcode default shifts if files are not found (initial run)
            initializeDoctorShifts(); // NEW: Separate method for shifts
        }
    }
    
    // NEW: Method to initialize default doctor shifts
    private void initializeDoctorShifts() {
        this.doctorShifts = new HashMap<>();
        // Hardcoded example shifts (D-101 and D-102 should match actual Doctor IDs if needed)
        this.doctorShifts.put("D-101", "Mon, Wed, Fri: 9:00 AM - 2:00 PM");
        this.doctorShifts.put("D-102", "Tue, Thu, Sat: 10:00 AM - 4:00 PM");
        try {
            saveDoctorShifts(); // Try to save the default shifts
        } catch (DataPersistenceException e) {
             System.err.println("Could not save default shifts: " + e.getMessage());
        }
    }


    // --- Core Methods ---
    @Override
    public void addPatient(Patient p) throws DataPersistenceException {
        this.patientList.add(p);
        saveAllData(); 
    }

    @Override
    public void addDoctor(Doctor d) throws DataPersistenceException {
        this.doctorMap.put(d.getDoctorID(), d);
        saveAllData(); 
    }
    
    // NEW: Add Appointment
    @Override
    public void addAppointment(Appointment a) throws DataPersistenceException {
        this.appointmentList.add(a);
        saveAppointments(); // Save immediately after adding an appointment
    }
    
    // NEW: Get Patient History (filtering the list by patientID)
    @Override
    public List<Appointment> getPatientHistory(String patientID) {
        List<Appointment> history = new ArrayList<>();
        // Use a simple loop to filter appointments by ID (Unit 5)
        for (Appointment a : appointmentList) {
            if (a.getPatientID().equals(patientID)) {
                history.add(a);
            }
        }
        return history;
    }
    
    // NEW: Get Doctor Shifts
    @Override
    public Map<String, String> getDoctorShifts() {
        return this.doctorShifts;
    }

    @Override
    public Patient findPatientById(String id) {
        for (Patient p : patientList) {
            if (p.getPatientID().equals(id)) {
                return p;
            }
        }
        return null;
    }
    
    @Override
    public Doctor findDoctorById(String id) {
        return this.doctorMap.get(id); 
    }

    @Override
    public List<Patient> getAllPatients() {
        return this.patientList;
    }

    // --- I/O Stream Methods (Module 4) ---
    
    // Master save method, calls all individual save methods
    public void saveAllData() throws DataPersistenceException {
        // Save core patient/doctor data
        savePatients();
        saveDoctors();
        // Save appointments and shifts
        saveAppointments();
        saveDoctorShifts();
    }
    
    // Separate save method for Appointments
    private void saveAppointments() throws DataPersistenceException {
         try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(APPOINTMENT_FILE))) {
            out.writeObject(appointmentList);
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to save appointment data.", e);
        }
    }
    
    // Separate save method for Doctor Shifts
    private void saveDoctorShifts() throws DataPersistenceException {
         try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SHIFTS_FILE))) {
            out.writeObject(doctorShifts);
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to save doctor shifts.", e);
        }
    }
    
    // Existing save methods remain the same (savePatients and saveDoctors)
    private void savePatients() throws DataPersistenceException {
         try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(PATIENT_FILE))) {
            out.writeObject(patientList);
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to save patient data.", e);
        }
    }
    
    private void saveDoctors() throws DataPersistenceException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DOCTOR_FILE))) {
            out.writeObject(doctorMap); 
        } catch (IOException e) {
            throw new DataPersistenceException("Failed to save doctor data.", e);
        }
    }
    

    @SuppressWarnings("unchecked")
    public void loadAllData() throws DataPersistenceException {
        // --- Load Patients (Existing) ---
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(PATIENT_FILE))) {
            patientList = (List<Patient>) in.readObject();
        } catch (FileNotFoundException e) {
            throw new DataPersistenceException("No patient file found.", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataPersistenceException("Failed to load patient data.", e);
        }

        // --- Load Doctors (Existing) ---
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DOCTOR_FILE))) {
            doctorMap = (Map<String, Doctor>) in.readObject();
        } catch (FileNotFoundException e) {
            throw new DataPersistenceException("No doctor file found.", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataPersistenceException("Failed to load doctor data.", e);
        }
        
        // --- Load Appointments (NEW) ---
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(APPOINTMENT_FILE))) {
            appointmentList = (List<Appointment>) in.readObject();
        } catch (FileNotFoundException e) {
            throw new DataPersistenceException("No appointment file found.", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataPersistenceException("Failed to load appointment data.", e);
        }
        
        // --- Load Doctor Shifts (NEW) ---
         try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SHIFTS_FILE))) {
            doctorShifts = (Map<String, String>) in.readObject();
        } catch (FileNotFoundException e) {
            // If shifts file is not found, we use the default hardcoded initialization
            initializeDoctorShifts();
            System.err.println("Shifts file not found. Using default schedules.");
        } catch (IOException | ClassNotFoundException e) {
            throw new DataPersistenceException("Failed to load doctor shifts.", e);
        }
    }
}