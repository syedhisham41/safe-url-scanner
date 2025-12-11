package com.syedhisham41.safe_url_scanner.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.syedhisham41.safe_url_scanner.Config.LogConfig;
import com.syedhisham41.safe_url_scanner.DTO.ScanRequest;
import com.syedhisham41.safe_url_scanner.DTO.ScanResponse;
import com.syedhisham41.safe_url_scanner.Service.Http.HttpFetchService;

import reactor.core.publisher.Mono;

@Service
public class ScanUrlService {

    Logger logger = LoggerFactory.getLogger(ScanUrlService.class);

    private final HttpFetchService fetchService;

    private final ScoreGeneratorService scoreService;

    public ScanUrlService(HttpFetchService fetchService, ScoreGeneratorService scoreService) {
        this.fetchService = fetchService;
        this.scoreService = scoreService;
    }

    public Mono<ScanResponse> scanUrl(ScanRequest urlRequest) {

        return Mono.defer(() -> {

            logger.info("Starting ScanUrlService ...");

            return fetchService.fetchUrl(urlRequest.getUrl())
                    .flatMap(fetchResponse -> {
                        // ScoreGeneratorResponse score = scoreService.generateScore(fetchResponse);
                        return Mono.fromCallable(() -> scoreService.generateScore(fetchResponse))
                                .contextWrite(ctx -> ctx.put(LogConfig.STAGE, "ScoreGeneratorService"))
                                .map(score -> new ScanResponse(
                                        fetchResponse.getOriginalUrl(),
                                        fetchResponse.getFinalUrl(),
                                        fetchResponse.getStatusCode(),
                                        fetchResponse.getRedirectCount(), fetchResponse.getSslData(),
                                        fetchResponse.getMetaData(),
                                        score.getPhishingScore(),
                                        score.getVerdict(), fetchResponse.getContentType(),
                                        fetchResponse.getResponseTimeMs(),
                                        fetchResponse.getErrorResponse()));
                    });
        }).contextWrite(ctx -> ctx.put(LogConfig.STAGE, "ScanUrlService"));

    }

}
