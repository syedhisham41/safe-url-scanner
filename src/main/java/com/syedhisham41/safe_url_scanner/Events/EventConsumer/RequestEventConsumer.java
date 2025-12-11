package com.syedhisham41.safe_url_scanner.Events.EventConsumer;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.syedhisham41.safe_url_scanner.Config.LogConfig;
import com.syedhisham41.safe_url_scanner.Config.RabbitMQConfig;
import com.syedhisham41.safe_url_scanner.Config.ScanMetricsConfig;
import com.syedhisham41.safe_url_scanner.Constants.StatusTypes;
import com.syedhisham41.safe_url_scanner.DTO.ScanResponse;
import com.syedhisham41.safe_url_scanner.Events.DTO.UrlEventRequest;
import com.syedhisham41.safe_url_scanner.Events.DTO.UrlEventResponse;
import com.syedhisham41.safe_url_scanner.Events.DTO.UrlEventStatusResponse;
import com.syedhisham41.safe_url_scanner.Events.EventPublisher.ResultsEventPublisher;
import com.syedhisham41.safe_url_scanner.Events.EventPublisher.StatusEventsPublisher;
import com.syedhisham41.safe_url_scanner.Service.ScanUrlService;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

@Component
public class RequestEventConsumer {

        Logger logger = LoggerFactory.getLogger(RequestEventConsumer.class);

        @Autowired
        private Tracer tracer;

        @Autowired
        private ObservationRegistry observationRegistry;

        private final ResultsEventPublisher resultPublisher;

        private final StatusEventsPublisher statusPublisher;

        private final ScanUrlService scanService;

        private final ScanMetricsConfig metrics;

        public RequestEventConsumer(ResultsEventPublisher resultPublisher, StatusEventsPublisher statusPublisher,
                        ScanUrlService scanService, ScanMetricsConfig metrics) {
                this.resultPublisher = resultPublisher;
                this.statusPublisher = statusPublisher;
                this.scanService = scanService;
                this.metrics = metrics;
        }

        @RabbitListener(queues = RabbitMQConfig.REQUEST_QUEUE, concurrency = "3-10")
        public void scanUrl(UrlEventRequest request) {

                statusPublisher.publishStatus(new UrlEventStatusResponse(request.getJobId(), request.getRequestId(),
                                StatusTypes.STARTED, Instant.now()));
                statusPublisher.publishStatus(new UrlEventStatusResponse(request.getJobId(), request.getRequestId(),
                                StatusTypes.IN_PROGRESS, Instant.now()));
                try {

                        Observation observation = Observation.createNotStarted("rabbitmq.process", observationRegistry);
                        observation.start();
                        Span span = tracer.currentSpan();

                        try (Tracer.SpanInScope ws = this.tracer.withSpan(span)) {

                                ScanResponse scanResponse = scanService.scanUrl(request.getUrlRequest())
                                                .contextWrite(ctx -> ctx.put(LogConfig.JOB_ID, request.getJobId())
                                                                .put(LogConfig.REQUEST_ID, request.getRequestId())
                                                                .put(LogConfig.FLOW_TYPE, "MQ")
                                                                .put(LogConfig.STAGE, "ScanUrlService")
                                                                .put(ObservationThreadLocalAccessor.KEY, observation))
                                                .doOnSubscribe(sub -> {
                                                        metrics.recordScan();
                                                        metrics.recordMqScan();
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
                                                .block();

                                statusPublisher.publishStatus(
                                                new UrlEventStatusResponse(request.getJobId(), request.getRequestId(),
                                                                StatusTypes.COMPLETED, Instant.now()));
                                resultPublisher.publishResult(
                                                new UrlEventResponse(request.getJobId(), request.getRequestId(),
                                                                scanResponse.getFinalUrl(),
                                                                scanResponse.getPhishingScore(),
                                                                scanResponse.getVerdict(),
                                                                scanResponse.getResponseTimeMs(),
                                                                scanResponse.getErrorMessage(),
                                                                Instant.now()));
                        } finally {
                                observation.stop();
                        }

                } catch (Exception ex) {
                        statusPublisher.publishStatus(
                                        new UrlEventStatusResponse(request.getJobId(), request.getRequestId(),
                                                        StatusTypes.FAILED, Instant.now()));

                        resultPublisher.publishResult(new UrlEventResponse(request.getJobId(), request.getRequestId(),
                                        request.getUrlRequest().getUrl(), -1, null, 0,
                                        ex.getLocalizedMessage(), Instant.now()));
                }

        }

}
