package org.sistemagestion.backend.exception;

// Parámetros de la solicitud inválidos (400). El mensaje se escribe para el usuario: se envía tal cual
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
