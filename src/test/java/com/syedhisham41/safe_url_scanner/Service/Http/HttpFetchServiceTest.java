package com.syedhisham41.safe_url_scanner.Service.Http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.syedhisham41.safe_url_scanner.DTO.RedirectResult;
import com.syedhisham41.safe_url_scanner.DTO.URLMetadata;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
public class HttpFetchServiceTest {

    private MockWebServer mockServer;

    private HttpFetchService service;

    @BeforeEach
    public void setUp() throws IOException {
        mockServer = new MockWebServer();
        mockServer.start();

        WebClient testClient = WebClient.builder().baseUrl(mockServer.url("/").toString()).build();

        service = Mockito.spy(new HttpFetchService(testClient));
    }

    @AfterEach
    public void tearDown() throws IOException {
        mockServer.shutdown();
    }

    @Test
    public void test_fetch_url_success() throws InterruptedException {

        String startUrl = mockServer.url("/start").toString();
        String finalUrl = mockServer.url("/final").toString();

        // mockServer.enqueue(new
        // MockResponse().setResponseCode(301).addHeader("Location", finalUrl));
        mockServer.enqueue(new MockResponse().setResponseCode(200).addHeader("Content-Type", "text/html").setBody("""
                <html>
                    <head>
                        <title>Test Page</title>
                        <meta name="description" content="A mock page"/>
                    </head>
                    <body>Hello</body>
                </html>
                """));

        // Mockito.doReturn(Mono.just(SSLData.noSsl()))
        // .when(service).extractSSLDataIfHttps(Mockito.anyString());

        Mockito.doReturn(Mono.just(new URLMetadata("Test Page", "A mock page")))
                .when(service).extractHtmlMetaData(Mockito.any());

        Mockito.doReturn(Mono.just(new RedirectResult(finalUrl, 1)))
                .when(service).followRedirects(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt());

        StepVerifier.create(service.fetchUrl(startUrl)).assertNext(res -> {
            assertEquals(200, res.getStatusCode());
            assertEquals("text/html", res.getContentType());
            assertEquals(finalUrl, res.getFinalUrl());
            assertEquals("Test Page", res.getMetaData().getTitle());
            assertEquals("A mock page", res.getMetaData().getDescription());
            assertEquals(1, res.getRedirectCount());
        }).verifyComplete();

        RecordedRequest r1 = mockServer.takeRequest();
        assertEquals("/final", r1.getPath());

        // RecordedRequest r2 = mockServer.takeRequest();
        // assertEquals("/final", r2.getPath());

    }
}
