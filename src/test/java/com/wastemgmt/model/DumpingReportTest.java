package com.wastemgmt.model;

import com.wastemgmt.exception.InvalidReportTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DumpingReportTest {

    private User citizen;

    @BeforeEach
    void setUp() {
        Area area = new Area(new City("Karachi"), "Saddar");
        citizen = new User("Ali Khan", "ali@test.com", "hash", Role.CITIZEN, area);
    }

    private DumpingReport newReport() {
        return new DumpingReport(citizen, 24.8607, 67.0011, "Garbage heap near the market");
    }

    @Test
    void newReportIsPending() {
        assertEquals(ReportStatus.PENDING, newReport().getStatus());
    }

    @Test
    void pendingReportCanBeVerifiedThenResolved() {
        DumpingReport report = newReport();

        report.verify();
        assertEquals(ReportStatus.VERIFIED, report.getStatus());

        report.resolve();
        assertEquals(ReportStatus.RESOLVED, report.getStatus());
    }

    @Test
    void pendingReportCanBeRejected() {
        DumpingReport report = newReport();

        report.reject();

        assertEquals(ReportStatus.REJECTED, report.getStatus());
    }

    @Test
    void cannotResolveWithoutVerifying() {
        DumpingReport report = newReport();

        assertThrows(InvalidReportTransitionException.class, report::resolve);
    }

    @Test
    void resolvedReportCannotChangeAgain() {
        DumpingReport report = newReport();
        report.verify();
        report.resolve();

        assertThrows(InvalidReportTransitionException.class, report::reject);
    }

    @Test
    void invalidCoordinatesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new DumpingReport(citizen, 123.0, 67.0, "Wrong latitude"));
        assertThrows(IllegalArgumentException.class,
                () -> new DumpingReport(citizen, 24.0, 200.0, "Wrong longitude"));
    }
}
