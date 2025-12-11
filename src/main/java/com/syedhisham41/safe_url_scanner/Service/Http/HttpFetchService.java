package com.syedhisham41.safe_url_scanner.Service.Http;

import java.net.URI;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;

import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.syedhisham41.safe_url_scanner.Config.LogConfig;
import com.syedhisham41.safe_url_scanner.DTO.HttpFetchResponse;
import com.syedhisham41.safe_url_scanner.DTO.RedirectResult;
import com.syedhisham41.safe_url_scanner.DTO.SSLData;
import com.syedhisham41.safe_url_scanner.DTO.URLMetadata;

import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.netty.http.client.PrematureCloseException;

@Service
public class HttpFetchService {

    Logger logger = LoggerFactory.getLogger(HttpFetchService.class);

    private final WebClient httpClient;

    public HttpFetchService(@Qualifier(value = "noRedirectWebClient") WebClient httpClient) {
        this.httpClient = httpClient;

    }

    public Mono<HttpFetchResponse> fetchUrl(String url) {

        return Mono.defer(() -> {

            logger.info("starting HttpFetchService ...");

            logger.debug("calling fetchUrl() ...");

            int maxRedirects = 50;
            long start = System.currentTimeMillis();

            return followRedirects(url, 0, maxRedirects).flatMap(finalUrl -> {
                Mono<Object[]> mainMono = Mono.defer(() -> httpClient.get()
                        .uri(finalUrl.getFinalUrl())
                        .exchangeToMono(response -> {
                            Integer status = response.statusCode().value();
                            String contentType = response.headers().contentType().map(Object::toString).orElse(null);
                            String errorResponse = "";

                            return response.bodyToMono(String.class).flatMap(body -> {
                                boolean contentIsHtml = contentType != null && contentType.contains("text/html");

                                Mono<URLMetadata> metaData = contentIsHtml
                                        ? extractHtmlMetaData(Mono.just(body))
                                        : Mono.just(new URLMetadata("", ""));

                                return metaData
                                        .map(meta -> new Object[] { status, contentType, body, meta, errorResponse });
                            });
                        })).onErrorResume(ex -> {
                            Throwable unwrapped = Exceptions.unwrap(ex);
                            if (unwrapped instanceof PrematureCloseException) {
                                return Mono.just(new Object[] { 400, "null", "",
                                        new URLMetadata("", ""), ex.getLocalizedMessage() });
                            }
                            return Mono.error(unwrapped);
                        });

                boolean originallyHttps = finalUrl.getFinalUrl().toLowerCase().startsWith("https");
                Mono<SSLData> sslMono = originallyHttps ? extractSSLDataIfHttps(finalUrl.getFinalUrl())
                        .onErrorResume(e -> Mono.just(SSLData.timeout()))
                        : Mono.just(SSLData.noSsl());

                return Mono.zip(mainMono, sslMono).map(tuple -> {
                    Object[] http = tuple.getT1();
                    SSLData ssl = tuple.getT2();
                    long end = System.currentTimeMillis();

                    int status = (Integer) http[0];
                    String contentType = (String) http[1];
                    String body = (String) http[2];
                    URLMetadata metaData = (URLMetadata) http[3];
                    String error = (String) http[4];
                    return new HttpFetchResponse(url, finalUrl.getFinalUrl(), status, contentType, end - start, body,
                            finalUrl.getRedirectCount(), ssl, metaData, error);
                });
            });
        }).contextWrite(ctx -> ctx.put(LogConfig.STAGE, "HttpFetchService"));

    }

    protected Mono<RedirectResult> followRedirects(String url, int count, int maxRedirects) {

        logger.debug("calling followRedirects() ...");
        
        if (count >= maxRedirects) {
            return Mono.just(new RedirectResult(url, count));
        }

        return httpClient.get()
                .uri(url)
                .exchangeToMono(response -> {

                    int status = response.statusCode().value();
                    boolean isRedirect = status == 301 || status == 302 || status == 303 || status == 307
                            || status == 308;

                    String location = response.headers().asHttpHeaders().getFirst("Location");

                    if (!isRedirect || location == null) {
                        return response.releaseBody()
                                .thenReturn(new RedirectResult(url, count));
                    }

                    String nextUrl = resolveAbsoluteUrl(url, location);

                    return response.releaseBody()
                            .then(followRedirects(nextUrl, count + 1, maxRedirects));
                }).onErrorResume(ex -> {
                    Throwable unwrapped = Exceptions.unwrap(ex);
                    if (unwrapped instanceof PrematureCloseException) {
                        return Mono.just(new RedirectResult(url, 0));
                    }
                    return Mono.error(ex);
                });
    }

    private String resolveAbsoluteUrl(String currentUrl, String location) {
        URI base = URI.create(currentUrl);
        URI resolved = base.resolve(location);
        return resolved.toString();
    }

    protected Mono<SSLData> extractSSLDataIfHttps(String url) {

        logger.debug("calling extractSSLDataIfHttps() ...");

        if (!url.toLowerCase().startsWith("https")) {
            return Mono.just(SSLData.noSsl());
        }

        return Mono.fromCallable(() -> {

            try {
                URI parsed = new URI(url);
                String host = parsed.getHost();
                int port = parsed.getPort() == -1 ? 443 : parsed.getPort();

                SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();

                try (SSLSocket socket = (SSLSocket) factory.createSocket(host, port)) {

                    socket.setSoTimeout(5000);
                    socket.startHandshake();

                    SSLSession session = socket.getSession();

                    boolean isValid = session.isValid();
                    String protocol = session.getProtocol();
                    String cipher = session.getCipherSuite();

                    Certificate[] certs = session.getPeerCertificates();
                    X509Certificate cert = (X509Certificate) certs[0];

                    long days = Duration.between(Instant.now(),
                            cert.getNotAfter().toInstant())
                            .toDays();

                    String issuer = cert.getIssuerX500Principal().toString();

                    return new SSLData(isValid, days, protocol, cipher, issuer, "");
                }

            } catch (Exception ex) {
                // convert ANY error into SSLData object
                return SSLData.error("SSL_ERROR: " + ex.getMessage());
            }

        })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(10))
                .onErrorResume(ex -> Mono.just(SSLData.error("SSL_TIMEOUT_OR_FATAL: " + ex.getMessage())));
    }

    protected Mono<URLMetadata> extractHtmlMetaData(Mono<String> mainBody) {

        logger.debug("calling extractHtmlMetaData() ...");

        return mainBody.map(html -> {
            Document doc = Jsoup.parse(html);
            String title = doc.title();
            Element metaDesc = doc.selectFirst("meta[name=description]");
            String description = metaDesc != null ? metaDesc.attr("content") : null;
            return new URLMetadata(title, description);
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
