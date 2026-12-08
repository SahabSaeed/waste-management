package com.wastemgmt.repository;

import com.wastemgmt.model.DumpingReport;
import com.wastemgmt.model.ReportStatus;
import com.wastemgmt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DumpingReportRepository extends JpaRepository<DumpingReport, Long> {

    List<DumpingReport> findByReporterOrderByCreatedAtDesc(User reporter);

    List<DumpingReport> findAllByOrderByCreatedAtDesc();

    long countByStatus(ReportStatus status);
}
