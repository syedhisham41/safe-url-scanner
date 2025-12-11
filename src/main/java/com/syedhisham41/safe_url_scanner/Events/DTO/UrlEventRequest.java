package com.syedhisham41.safe_url_scanner.Events.DTO;

import java.time.Instant;

import com.syedhisham41.safe_url_scanner.DTO.ScanRequest;

public class UrlEventRequest {

    private String jobId;

    private String requestId;

    private ScanRequest urlRequest;

    private Instant createdAt;

    public UrlEventRequest() {
    }

    public UrlEventRequest(String jobId, String requestId, ScanRequest urlRequest, Instant createdAt) {
        this.jobId = jobId;
        this.requestId = requestId;
        this.urlRequest = urlRequest;
        this.createdAt = createdAt;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public ScanRequest getUrlRequest() {
        return urlRequest;
    }

    public void setUrlRequest(ScanRequest urlRequest) {
        this.urlRequest = urlRequest;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

}
