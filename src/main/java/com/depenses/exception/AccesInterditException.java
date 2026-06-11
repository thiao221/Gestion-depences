package com.depenses.exception;

// Tentative d'accès à une ressource qui n'appartient pas à l'utilisateur
public class AccesInterditException extends RuntimeException {
    public AccesInterditException(String message) {
        super(message);
    }
}
