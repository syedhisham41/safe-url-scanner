package com.syedhisham41.safe_url_scanner.Service;

import org.springframework.stereotype.Service;

import com.syedhisham41.safe_url_scanner.DTO.ScanRequest;
import com.syedhisham41.safe_url_scanner.DTO.ScanResponse;

import reactor.core.publisher.Mono;

@Service
public class ViewService {

    private final ScanUrlService scanService;

    public ViewService(ScanUrlService scanService) {
        this.scanService = scanService;
    }

    public String home() {
        return "index";
    }

    public Mono<ScanResponse> scan(ScanRequest request) {
        return scanService.scanUrl(request);

    }

}
