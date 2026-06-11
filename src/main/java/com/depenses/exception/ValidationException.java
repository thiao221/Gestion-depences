package com.depenses.exception;

// Exception de validation (montant <= 0, champs vides...)
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
