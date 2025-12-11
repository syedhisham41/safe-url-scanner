package com.syedhisham41.safe_url_scanner.Config;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

@Component
public class ScanMetricsConfig {

    private final Counter totalScanCount;

    private final Counter scanCountHttp;

    private final Counter scanCountMQ;

    private final Counter scanCountError;

    private final Counter scanCountSafe;

    private final Counter scanCountSuspicious;

    private final Counter scanCountDangerous;

    private final Timer scanDuration;

    private final MeterRegistry registry;

    public ScanMetricsConfig(MeterRegistry registry) {

        this.registry = registry;

        this.scanDuration = Timer.builder("scan_duration_seconds")
                .description("Time taken to scan a URL")
                .publishPercentiles(0.5, 0.95, 0.99)
                .publishPercentileHistogram()
                .register(registry);

        this.totalScanCount = Counter.builder("scan_count_total")
                .tag("request_source", "all")
                .register(registry);

        this.scanCountHttp = Counter.builder("scan_count_total")
                .tag("request_source", "http")
                .register(registry);

        this.scanCountMQ = Counter.builder("scan_count_total")
                .tag("request_source", "mq")
                .register(registry);

        this.scanCountSafe = Counter.builder("scan_result_total")
                .tag("result", "safe")
                .register(registry);

        this.scanCountSuspicious = Counter.builder("scan_result_total")
                .tag("result", "suspicious")
                .register(registry);

        this.scanCountDangerous = Counter.builder("scan_result_total")
                .tag("result", "dangerous")
                .register(registry);

        this.scanCountError = Counter.builder("scan_result_total")
                .tag("result", "error")
                .register(registry);
    }

    public void recordScan() {
        this.totalScanCount.increment();
    }

    public void recordHttpScan() {
        this.scanCountHttp.increment();
    }

    public void recordMqScan() {
        this.scanCountMQ.increment();
    }

    public void recordErrorScan() {
        this.scanCountError.increment();
    }

    public void recordSafeScan() {
        this.scanCountSafe.increment();
    }

    public void recordSuspiciousScan() {
        this.scanCountSuspicious.increment();
    }

    public void recordDangerousScan() {
        this.scanCountDangerous.increment();
    }

    public double getTotalScanCount() {
        return totalScanCount.count();
    }

    public double getScanCountHttp() {
        return scanCountHttp.count();
    }

    public double getScanCountMQ() {
        return scanCountMQ.count();
    }

    public double getScanCountSafe() {
        return scanCountSafe.count();
    }

    public double getScanCountSuspicious() {
        return scanCountSuspicious.count();
    }

    public double getScanCountDangerous() {
        return scanCountDangerous.count();
    }

    public double getScanCountError() {
        return scanCountError.count();
    }

    public Timer getScanDuration() {
        return scanDuration;
    }

    public MeterRegistry getRegistry() {
        return registry;
    }

}
