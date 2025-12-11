package com.syedhisham41.safe_url_scanner.DTO;

public class HttpFetchResponse {

    private String originalUrl;

    private String finalUrl;

    private int statusCode;

    private String contentType;

    private long responseTimeMs;

    private String body;

    private int redirectCount;

    private SSLData sslData;

    private URLMetadata metaData;

    private String errorResponse;

    public HttpFetchResponse() {
    }

    public HttpFetchResponse(String originalUrl, String finalUrl, int statusCode, String contentType,
            long responseTimeMs, String body, int redirectCount, SSLData sslData, URLMetadata metaData,
            String errorResponse) {
        this.originalUrl = originalUrl;
        this.finalUrl = finalUrl;
        this.statusCode = statusCode;
        this.contentType = contentType;
        this.responseTimeMs = responseTimeMs;
        this.body = body;
        this.redirectCount = redirectCount;
        this.sslData = sslData;
        this.metaData = metaData;
        this.errorResponse = errorResponse;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public String getFinalUrl() {
        return finalUrl;
    }

    public void setFinalUrl(String finalUrl) {
        this.finalUrl = finalUrl;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorResponse() {
        return errorResponse;
    }

    public void setErrorResponse(String errorResponse) {
        this.errorResponse = errorResponse;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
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

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public int getRedirectCount() {
        return redirectCount;
    }

    public void setRedirectCount(int redirectCount) {
        this.redirectCount = redirectCount;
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

}
