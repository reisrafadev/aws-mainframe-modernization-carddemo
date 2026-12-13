package com.carddemo.repository;

import com.carddemo.domain.BatchReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchReportRepository extends JpaRepository<BatchReport, Long> {

    List<BatchReport> findTop50ByOrderByCreatedAtDescReportIdDesc();

    List<BatchReport> findByJobExecutionId(Long jobExecutionId);
}
