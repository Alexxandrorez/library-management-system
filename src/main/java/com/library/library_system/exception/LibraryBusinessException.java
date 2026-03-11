package com.library.library_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class LibraryBusinessException extends RuntimeException {
    public LibraryBusinessException(String message) {
        super(message);
    }
}
