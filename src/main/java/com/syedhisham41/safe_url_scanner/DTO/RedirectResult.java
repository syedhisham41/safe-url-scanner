package com.syedhisham41.safe_url_scanner.DTO;

public class RedirectResult {

    private String finalUrl;

    private Integer redirectCount;

    public RedirectResult() {
    }

    public RedirectResult(String finalUrl, Integer redirectCount) {
        this.finalUrl = finalUrl;
        this.redirectCount = redirectCount;
    }

    public String getFinalUrl() {
        return finalUrl;
    }

    public void setFinalUrl(String finalUrl) {
        this.finalUrl = finalUrl;
    }

    public Integer getRedirectCount() {
        return redirectCount;
    }

    public void setRedirectCount(Integer redirectCount) {
        this.redirectCount = redirectCount;
    }

}
