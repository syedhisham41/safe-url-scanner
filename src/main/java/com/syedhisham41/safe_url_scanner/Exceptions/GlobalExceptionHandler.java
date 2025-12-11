package com.syedhisham41.safe_url_scanner.Exceptions;

import java.net.UnknownHostException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;
import com.syedhisham41.safe_url_scanner.DTO.ScanErrorResponse;

import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.PrematureCloseException;

@ControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(Throwable.class)
        public Mono<ResponseEntity<ScanErrorResponse>> handleAll(Throwable ex) {

                Throwable cause = Exceptions.unwrap(ex);
                String causeName = cause != null ? cause.getClass().getSimpleName() : "UnknownCause";
                String exName = ex.getClass().getSimpleName();
                String message = ex.getMessage();

                log.error("Global exception caught: {} | cause: {}", exName, causeName, ex);

                // 1. Premature close → suspicious
                if (cause instanceof PrematureCloseException ||
                                (cause instanceof WebClientRequestException wex &&
                                                wex.getCause() instanceof PrematureCloseException)) {

                        ScanErrorResponse response = new ScanErrorResponse(
                                        200,
                                        causeName,
                                        exName,
                                        message,
                                        60,
                                        Verdict.SUSPICIOUS);

                        return Mono.just(ResponseEntity.ok(response));
                }

                // 2. DNS failure → dangerous
                if (cause instanceof UnknownHostException ||
                                (cause instanceof WebClientRequestException wex &&
                                                wex.getCause() instanceof UnknownHostException)) {

                        ScanErrorResponse response = new ScanErrorResponse(
                                        200,
                                        causeName,
                                        exName,
                                        message,
                                        100,
                                        Verdict.DANGEROUS);

                        return Mono.just(ResponseEntity.ok(response));
                }

                // 3. Fallback → dangerous
                ScanErrorResponse fallback = new ScanErrorResponse(
                                200,
                                exName,
                                exName,
                                message,
                                80,
                                Verdict.DANGEROUS);

                return Mono.just(ResponseEntity.ok(fallback));
        }
}
