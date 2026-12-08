package com.wastemgmt.exception;

public class ReportNotFoundException extends RuntimeException {

    public ReportNotFoundException(Long id) {
        super("Dumping report " + id + " was not found");
    }
}
