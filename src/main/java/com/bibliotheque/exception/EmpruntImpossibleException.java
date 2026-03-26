package com.bibliotheque.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class EmpruntImpossibleException extends RuntimeException {
    public EmpruntImpossibleException(String message) {
        super(message);
    }
}