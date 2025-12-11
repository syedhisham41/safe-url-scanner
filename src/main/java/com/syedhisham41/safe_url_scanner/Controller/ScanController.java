package com.syedhisham41.safe_url_scanner.Controller;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.syedhisham41.safe_url_scanner.Config.LogConfig;
import com.syedhisham41.safe_url_scanner.Config.ScanMetricsConfig;
import com.syedhisham41.safe_url_scanner.DTO.ScanRequest;
import com.syedhisham41.safe_url_scanner.DTO.ScanResponse;
import com.syedhisham41.safe_url_scanner.Service.ScanUrlService;
import io.micrometer.core.instrument.Timer;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class ScanController {

    Logger logger = LoggerFactory.getLogger(ScanController.class);

    private final ScanUrlService service;

    private final ScanMetricsConfig metrics;

    public ScanController(ScanUrlService service, ScanMetricsConfig metrics) {
        this.service = service;
        this.metrics = metrics;
    }

    @PostMapping("/scan")
    public Mono<ScanResponse> scanUrl(@RequestBody ScanRequest scanUrl) {

        String jobId = "http-" + UUID.randomUUID();
        String flowType = "HTTP";
        String Stage = "controller";

        Timer.Sample duration = Timer.start(metrics.getRegistry());

        return Mono.defer(() -> {
            logger.info("Controller started");
            return service.scanUrl(scanUrl);
        }).contextWrite(
                ctx -> ctx.put(LogConfig.JOB_ID, jobId).put(LogConfig.FLOW_TYPE, flowType).put(LogConfig.STAGE,
                        Stage))
                .transform(LogConfig::withMdc)
                .doOnSubscribe(sub -> {
                    metrics.recordScan();
                    metrics.recordHttpScan();
                })
                .doOnError(err -> {
                    logger.error("url scan failed");
                    metrics.recordErrorScan();

                })
                .doOnNext(res -> {
                    logger.info("url scanned successfully");
                    switch (res.getVerdict()) {
                        case SAFE -> metrics.recordSafeScan();
                        case SUSPICIOUS -> metrics.recordSuspiciousScan();
                        case DANGEROUS -> metrics.recordDangerousScan();
                    }
                })
                .doFinally(signal -> {
                    duration.stop(metrics.getScanDuration());
                });

    }
}
