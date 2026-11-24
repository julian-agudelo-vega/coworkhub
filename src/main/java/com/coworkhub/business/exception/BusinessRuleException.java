package com.coworkhub.business.exception;

/**
 * Se viola una regla de negocio (RN-xx). La capa de presentación la traduce a 409.
 */
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
