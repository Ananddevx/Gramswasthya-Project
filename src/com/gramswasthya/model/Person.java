package com.gramswasthya.model;

// Must implement Serializable so it can be saved to a file (Module 2)
public abstract class Person implements java.io.Serializable {
    
    /**
	 * */
	private static final long serialVersionUID = -3372745388693081885L;
	// protected so subclasses (Patient, Doctor) can access them
    protected String name;
    protected int age;
    protected String gender;

    // Constructor to initialize the properties
    public Person(String name, int age, String gender) {
        this.name = name;
        this.age = age;
        this.gender = gender;
    }

    // Abstract method that subclasses MUST implement
    public abstract String getDetails();
    
    // --- NEW: Public Getters for UI visibility (Fixes error) ---
    
    public int getAge() {
        return age;
    }
    
    public String getGender() {
        return gender;
    }
}