package com.example.PetParadise.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "This animal has already been adopted!")
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
