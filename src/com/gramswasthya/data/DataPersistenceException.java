package com.gramswasthya.data;

public class DataPersistenceException extends Exception {

    // Add this to fix the yellow warning
    private static final long serialVersionUID = 1L;

    public DataPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}