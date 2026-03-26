package com.bibliotheque.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SuspensionImpossibleException extends RuntimeException {
    public SuspensionImpossibleException(String message) {
        super(message);
    }
}