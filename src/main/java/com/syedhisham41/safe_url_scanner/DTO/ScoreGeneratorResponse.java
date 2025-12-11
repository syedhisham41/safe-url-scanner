package com.syedhisham41.safe_url_scanner.DTO;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;

public class ScoreGeneratorResponse {

    private int phishingScore;

    private Verdict verdict;

    public ScoreGeneratorResponse() {
    }

    public ScoreGeneratorResponse(int phishingScore, Verdict verdict) {
        this.phishingScore = phishingScore;
        this.verdict = verdict;
    }

    public int getPhishingScore() {
        return phishingScore;
    }

    public void setPhishingScore(int phishingScore) {
        this.phishingScore = phishingScore;
    }

    public Verdict getVerdict() {
        return verdict;
    }

    public void setVerdict(Verdict verdict) {
        this.verdict = verdict;
    }

}
