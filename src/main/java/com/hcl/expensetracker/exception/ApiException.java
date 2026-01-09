package com.hcl.expensetracker.exception;

public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }
}
