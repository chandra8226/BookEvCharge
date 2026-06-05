package com.project.bookevcharge.Exception;

public class LocationNotEnabledException extends RuntimeException {
    
    public LocationNotEnabledException(String message) {
        super(message);
    }
    
    public LocationNotEnabledException(String message, Throwable cause) {
        super(message, cause);
    }
}

