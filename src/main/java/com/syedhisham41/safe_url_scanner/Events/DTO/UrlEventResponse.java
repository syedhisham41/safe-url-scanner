package com.syedhisham41.safe_url_scanner.Events.DTO;

import java.time.Instant;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;

public class UrlEventResponse {

    private String jobId;

    private String requestId;

    private String finalUrl;

    private int urlScore;

    private Verdict urlVerdict;

    private long responseTimeMs;

    private String errorMessage;

    private Instant validatedAt;

    public UrlEventResponse() {
    }

    public UrlEventResponse(String jobId, String requestId, String finalUrl, int urlScore, Verdict urlVerdict,
            long responseTimeMs,
            String errorMessage,
            Instant validatedAt) {
        this.jobId = jobId;
        this.requestId = requestId;
        this.finalUrl = finalUrl;
        this.urlScore = urlScore;
        this.urlVerdict = urlVerdict;
        this.responseTimeMs = responseTimeMs;
        this.errorMessage = errorMessage;
        this.validatedAt = validatedAt;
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

    public String getFinalUrl() {
        return finalUrl;
    }

    public void setFinalUrl(String finalUrl) {
        this.finalUrl = finalUrl;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public int getUrlScore() {
        return urlScore;
    }

    public void setUrlScore(int urlScore) {
        this.urlScore = urlScore;
    }

    public Verdict getUrlVerdict() {
        return urlVerdict;
    }

    public void setUrlVerdict(Verdict urlVerdict) {
        this.urlVerdict = urlVerdict;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getValidatedAt() {
        return validatedAt;
    }

    public void setValidatedAt(Instant validatedAt) {
        this.validatedAt = validatedAt;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

}
