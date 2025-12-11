package com.syedhisham41.safe_url_scanner.DTO;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;

public class ScanErrorResponse {

    private Integer status;

    private String exception;

    private String parentException;

    private String errorMessage;

    private int score;

    private Verdict verdict;

    public ScanErrorResponse() {
    }

    public ScanErrorResponse(Integer status, String className, String parentException, String errorMessage, int score,
            Verdict verdict) {
        this.status = status;
        this.exception = className;
        this.parentException = parentException;
        this.errorMessage = errorMessage;
        this.score = score;
        this.verdict = verdict;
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

    public String getException() {
        return exception;
    }

    public void setException(String className) {
        this.exception = className;
    }

    public String getParentException() {
        return parentException;
    }

    public void setParentException(String parentException) {
        this.parentException = parentException;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
    }

}
