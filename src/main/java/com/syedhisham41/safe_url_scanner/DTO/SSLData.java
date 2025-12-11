package com.syedhisham41.safe_url_scanner.DTO;

public class SSLData {

    private boolean valid;

    private long expiresInDays;

    private String protocol;

    private String cipherSuite;

    private String certIssuer;

    private String sslError;

    public SSLData() {
    }

    public SSLData(boolean valid, long expiresInDays, String protocol, String cipherSuite, String certIssuer,
            String sslError) {
        this.valid = valid;
        this.expiresInDays = expiresInDays;
        this.protocol = protocol;
        this.cipherSuite = cipherSuite;
        this.certIssuer = certIssuer;
        this.sslError = sslError;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public long getExpiresInDays() {
        return expiresInDays;
    }

    public void setExpiresInDays(long expiresInDays) {
        this.expiresInDays = expiresInDays;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getCipherSuite() {
        return cipherSuite;
    }

    public void setCipherSuite(String cipherSuite) {
        this.cipherSuite = cipherSuite;
    }

    public String getCertIssuer() {
        return certIssuer;
    }

    public String getSslError() {
        return sslError;
    }

    public void setSslError(String sslError) {
        this.sslError = sslError;
    }

    public void setCertIssuer(String certIssuer) {
        this.certIssuer = certIssuer;
    }

    public static SSLData noSsl() {
        return new SSLData(false, 0, null, null, null, "NO_SSL");
    }

    public static SSLData timeout() {
        return new SSLData(false, 0, null, null, null, "SSL_TIMEOUT");
    }

    public static SSLData error(String msg) {
        return new SSLData(false, 0, null, null, null, msg);
    }

}
