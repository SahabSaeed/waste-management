package com.wastemgmt.exception;

import com.wastemgmt.model.ReportStatus;

public class InvalidReportTransitionException extends RuntimeException {

    public InvalidReportTransitionException(ReportStatus from, ReportStatus to) {
        super("A report cannot move from " + from + " to " + to);
    }
}
