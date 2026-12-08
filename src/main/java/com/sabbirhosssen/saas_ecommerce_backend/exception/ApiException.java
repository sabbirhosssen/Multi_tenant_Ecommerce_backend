package com.sabbirhosssen.saas_ecommerce_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException{
    private final HttpStatus status;

    public  ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
