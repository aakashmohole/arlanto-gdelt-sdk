package org.arlanto.service;

import org.arlanto.model.MonitoringRequest;

public interface MonitoringService {
    String startMonitoring(MonitoringRequest request);
    void stopMonitoring(String jobId);
}
