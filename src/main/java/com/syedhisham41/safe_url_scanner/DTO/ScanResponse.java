package com.syedhisham41.safe_url_scanner.DTO;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;

public class ScanResponse {

    private String url;

    private String finalUrl;

    private Integer status;

    private Integer redirects;

    private SSLData sslData;

    private URLMetadata metaData;

    private Integer phishingScore;

    private Verdict verdict;

    private String contentType;

    private long responseTimeMs;

    private String errorMessage;

    public ScanResponse() {
    }

    public ScanResponse(String url, Integer status, String errorMessage) {
        this.url = url;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public ScanResponse(String url, String finalUrl, Integer status, Integer redirects, SSLData sslData,
            URLMetadata metaData, Integer phishingScore, Verdict verdict, String contentType, long responseTimeMs,
            String errorMessage) {
        this.url = url;
        this.finalUrl = finalUrl;
        this.status = status;
        this.redirects = redirects;
        this.sslData = sslData;
        this.metaData = metaData;
        this.phishingScore = phishingScore;
        this.verdict = verdict;
        this.contentType = contentType;
        this.responseTimeMs = responseTimeMs;
        this.errorMessage = errorMessage;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFinalUrl() {
        return finalUrl;
    }

    public void setFinalUrl(String finalUrl) {
        this.finalUrl = finalUrl;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getRedirects() {
        return redirects;
    }

    public void setRedirects(Integer redirects) {
        this.redirects = redirects;
    }

    public SSLData getSslData() {
        return sslData;
    }

    public void setSslData(SSLData sslData) {
        this.sslData = sslData;
    }

    public URLMetadata getMetaData() {
        return metaData;
    }

    public void setMetaData(URLMetadata metaData) {
        this.metaData = metaData;
    }

    public Integer getPhishingScore() {
        return phishingScore;
    }

    public void setPhishingScore(Integer phishingScore) {
        this.phishingScore = phishingScore;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }
}