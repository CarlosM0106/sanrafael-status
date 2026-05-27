package dev.carmej.sanrafael.core.port;

import dev.carmej.sanrafael.core.dto.ReportDTO;

import java.net.URL;

public interface HealthReportGateway {
    ReportDTO getHealthReport(URL url);
}
