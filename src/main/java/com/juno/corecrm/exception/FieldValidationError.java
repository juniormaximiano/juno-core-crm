package com.juno.corecrm.exception;

public record FieldValidationError(String field, String message) {
}
