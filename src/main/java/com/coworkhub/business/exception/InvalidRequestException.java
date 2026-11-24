package com.coworkhub.business.exception;

/** Datos con formato o combinación inválida que no son una regla de negocio. Se traduce a 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
