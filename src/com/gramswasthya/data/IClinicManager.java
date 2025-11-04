package com.gramswasthya.data;

import com.gramswasthya.model.Doctor;
import com.gramswasthya.model.Patient;
import com.gramswasthya.model.Appointment; // NEW: Import Appointment

import java.util.List;
import java.util.Map; // NEW: Import Map

public interface IClinicManager {

    void addPatient(Patient p) throws DataPersistenceException;
    void addDoctor(Doctor d) throws DataPersistenceException;
    
    // NEW: Appointment methods
    void addAppointment(Appointment a) throws DataPersistenceException;
    List<Appointment> getPatientHistory(String patientID);
    
    // NEW: Doctor Shift methods
    Map<String, String> getDoctorShifts();

    Patient findPatientById(String id);
    Doctor findDoctorById(String id);
    List<Patient> getAllPatients();
}