package com.resumeiq.service;

public interface ReportService {

    byte[] generateReport(Long resumeId, Long userId);
}
