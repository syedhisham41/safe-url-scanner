package com.syedhisham41.safe_url_scanner.Service;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.syedhisham41.safe_url_scanner.Constants.Verdict;
import com.syedhisham41.safe_url_scanner.DTO.HttpFetchResponse;
import com.syedhisham41.safe_url_scanner.DTO.SSLData;
import com.syedhisham41.safe_url_scanner.DTO.ScoreGeneratorResponse;
import com.syedhisham41.safe_url_scanner.DTO.URLMetadata;

@Service
public class ScoreGeneratorService {

    Logger logger = LoggerFactory.getLogger(ScoreGeneratorService.class);

    public ScoreGeneratorResponse generateScore(HttpFetchResponse fetchResponse) {

        Verdict verdict;

        int contentTypeScore = computeContentTypeScore(fetchResponse.getContentType());
        int metaDataScore = computeURLMetaDataScore(fetchResponse.getMetaData());
        int sslDataScore = computeSSLDataScore(fetchResponse.getSslData());
        int redirectScore = computeRedirectScore(fetchResponse.getRedirectCount());
        int domainScore = computeDomainScore(fetchResponse.getFinalUrl());


        logger.info("contentTypeScore: " + contentTypeScore +
                        " metaDataScore: " + metaDataScore +
                        " sslDataScore: " + sslDataScore +
                        " redirectScore: " + redirectScore +
                        " domainScore: " + domainScore);

        // APPLY WEIGHTS
        double weightedScore = (contentTypeScore * 0.8) +
                (metaDataScore * 1.0) +
                (sslDataScore * 2.0) +
                (redirectScore * 1.2) +
                (domainScore * 1.8);

        // NORMALIZE TO 100
        int finalScore = (int) Math.min(100, weightedScore);

        if (finalScore < 40)
            verdict = Verdict.SAFE;
        else if (finalScore > 60)
            verdict = Verdict.DANGEROUS;
        else
            verdict = Verdict.SUSPICIOUS;

        return new ScoreGeneratorResponse(finalScore, verdict);
    }

    private int computeContentTypeScore(String contentType) {

        if (contentType == null || contentType.isBlank()) {
            return 20;
        }

        contentType = contentType.toLowerCase();

        // --- Low-risk content types (normal web pages/APIs)
        if (contentType.contains("text/html") ||
                contentType.contains("application/xhtml+xml")) {
            return 0;
        }

        if (contentType.contains("application/json") ||
                contentType.contains("text/plain") ||
                contentType.contains("text/css") ||
                contentType.contains("text/javascript") ||
                contentType.contains("application/javascript")) {
            return 5;
        }

        // --- Medium-risk content types
        if (contentType.contains("image/") ||
                contentType.contains("video/") ||
                contentType.contains("audio/")) {
            return 10;
        }

        if (contentType.contains("application/pdf")) {
            return 25;
        }

        // --- High-risk content types (dangerous downloads)
        if (contentType.contains("application/zip") ||
                contentType.contains("application/x-zip") ||
                contentType.contains("application/x-rar") ||
                contentType.contains("application/octet-stream")) {
            return 50;
        }

        // --- Very high-risk executable content
        if (contentType.contains("application/x-msdownload") ||
                contentType.contains("application/x-executable") ||
                contentType.contains("application/vnd.android.package-archive") || // .apk
                contentType.contains("application/x-dosexec")) { // PE files
            return 70;
        }

        return 20;
    }

    private int computeURLMetaDataScore(URLMetadata metaData) {

        if (metaData == null) {
            return 20;
        }

        int score = 0;

        if (metaData.getTitle().isEmpty() || metaData.getTitle().isBlank()) {
            score += 20;
        } else {

            String title = metaData.getTitle().toLowerCase();

            // Spam patterns
            if (title.contains("verify") || title.contains("login") || title.contains("update")
                    || title.contains("security") || title.contains("reset")) {
                score += 20;
            }
            // Extremely short description
            if (title.length() < 5)
                score += 10;

        }

        if (metaData.getDescription() == null || metaData.getDescription().isBlank()) {
            score += 15;
        } else {

            String desc = metaData.getDescription().toLowerCase();

            // Spam patterns
            if (desc.contains("win money") || desc.contains("free") ||
                    desc.contains("gift") || desc.contains("click here") ||
                    desc.contains("urgent")) {

                score += 20;
            }

            // Extremely short description
            if (desc.length() < 20) {
                score += 10;
            }
        }
        return score;
    }

    private int computeSSLDataScore(SSLData ssl) {

        if (ssl == null)
            return 30;

        int score = 0;

        // 1. Certificate validity
        if (!ssl.isValid()) {
            score += 25;
        }

        // 2. Expiry days
        if (ssl.getExpiresInDays() < 0) {
            score += 30;
        } else if (ssl.getExpiresInDays() < 15) {
            score += 10;
        }

        // 3. Protocol check
        String protocol = ssl.getProtocol();
        if (protocol != null) {
            protocol = protocol.toLowerCase();
            if (protocol.contains("ssl") ||
                    protocol.contains("tlsv1.0") ||
                    protocol.contains("tlsv1.1") ||
                    protocol.equals("tlsv1")) {
                score += 15;
            }
        } else {
            score += 20;
        }

        // 4. Cipher suite
        String cipher = ssl.getCipherSuite();
        if (cipher != null) {
            String c = cipher.toLowerCase();
            if (c.contains("rc4") || c.contains("md5") || c.contains("null") || c.contains("export")) {
                score += 10;
            }
        }

        // 5. Issuer
        String issuer = ssl.getCertIssuer();
        if (issuer == null || issuer.isBlank()) {
            score += 15;
        } else {
            String lower = issuer.toLowerCase();

            // suspicious issuer patterns
            if (lower.contains("self-signed") ||
                    lower.contains("unknown") ||
                    lower.contains("fake") ||
                    lower.contains("invalid") ||
                    lower.contains("mitm") ||
                    lower.contains("intercept") ||
                    lower.contains("kaspersky") ||
                    lower.contains("fortinet")) {
                score += 20;
            }
        }

        // 6. SSL error
        if (ssl.getSslError() != null && !ssl.getSslError().isBlank()) {
            score += 20;
        }

        return score;
    }

    private int computeRedirectScore(int redirects) {

        int score = 0;
        if (redirects <= 2)
            return score;
        else {
            if (redirects <= 5)
                score += 10;
            if (redirects >= 10)
                score += 40;
        }

        return score;
    }

    private int computeDomainScore(String finalUrl) {
        String domain = extractDomain(finalUrl);
        if (domain == null)
            return 20;

        int score = 0;
        String lower = domain.toLowerCase();

        // 1. Suspicious TLD
        String[] badTlds = { ".xyz", ".top", ".click", ".shop", ".live", ".online", ".info", ".store", ".ru", ".cn",
                ".tk" };
        for (String tld : badTlds) {
            if (lower.endsWith(tld)) {
                score += 10;
                break;
            }
        }

        // 2. Too many subdomains (phishing hides brand)
        int dotCount = lower.split("\\.").length - 1;
        if (dotCount >= 4)
            score += 10;
        else if (dotCount == 3)
            score += 5;

        // 3. Phishing keywords in domain
        String[] badWords = { "login", "verify", "secure", "account", "support", "update", "billing", "auth", "reset",
                "unlock", "bank" };
        for (String w : badWords) {
            if (lower.contains(w)) {
                score += 10;
                break;
            }
        }

        // 4. Homograph detection
        if (lower.contains("xn--") || containsUnicode(lower)) {
            score += 5;
        }

        // 5. Hyphen overuse
        long hyphenCount = lower.chars().filter(c -> c == '-').count();
        if (hyphenCount >= 3)
            score += 5;

        // 6. Brand impersonation (Google, Apple, PayPal, Amazon…)
        String[] brands = { "google", "apple", "paypal", "amazon", "microsoft", "facebook", "instagram" };
        for (String b : brands) {
            if (lower.contains(b)) {
                // but domain is NOT the real brand!
                if (!lower.equals(b + ".com") && !lower.endsWith("." + b + ".com")) {
                    score += 10;
                }
            }
        }

        return score;
    }

    private boolean containsUnicode(String str) {
        return str.chars().anyMatch(c -> c > 127);
    }

    private String extractDomain(String url) {
        try {
            URI uri = URI.create(url);
            return uri.getHost();
        } catch (Exception e) {
            return null;
        }
    }

}
