package com.cognifyz.lab.task06;

import com.cognifyz.lab.task06.http.HttpFetcher;
import com.cognifyz.lab.task06.http.HttpResponseData;
import com.cognifyz.lab.task06.http.SafeHttpClient;
import com.cognifyz.lab.task06.http.SsrfGuard;
import com.cognifyz.lab.task06.service.ScrapeException;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafeHttpClientTest {

    private static SsrfGuard mixedResolverGuard() {
        return new SsrfGuard(host -> {
            if ("internal.example".equalsIgnoreCase(host)) {
                return new InetAddress[]{InetAddress.getByName("10.0.0.5")};
            }
            return new InetAddress[]{InetAddress.getByName("93.184.216.34")};
        });
    }

    @Test
    void followsValidRedirectAndReturnsFinalPage() {
        HttpFetcher fetcher = uri -> {
            if (uri.toString().endsWith("/old")) {
                return new HttpResponseData(uri.toString(), 302, "text/html", "", "/new");
            }
            return new HttpResponseData(uri.toString(), 200, "text/html", "<title>Moved</title>");
        };

        HttpResponseData result = new SafeHttpClient(fetcher, mixedResolverGuard())
                .fetchSafely(URI.create("https://public.example/old"));
        assertEquals(200, result.statusCode());
        assertEquals("https://public.example/new", result.finalUrl());
    }

    @Test
    void blocksRedirectToInternalAddressAndExceedingMaxRedirectsAndLoops() {
        HttpFetcher ssrfRedirect = uri -> new HttpResponseData(
                uri.toString(), 302, "text/html", "", "http://internal.example/secret");
        assertTrue(assertThrows(ScrapeException.class,
                () -> new SafeHttpClient(ssrfRedirect, mixedResolverGuard())
                        .fetchSafely(URI.create("https://public.example/start")))
                .getMessage().contains("SSRF"));

        HttpFetcher loop = uri -> new HttpResponseData(uri.toString(), 302, "text/html", "", uri.toString());
        assertTrue(assertThrows(ScrapeException.class,
                () -> new SafeHttpClient(loop, mixedResolverGuard())
                        .fetchSafely(URI.create("https://public.example/loop")))
                .getMessage().contains("loop"));

        int[] counter = {0};
        HttpFetcher chain = uri -> new HttpResponseData(
                uri.toString(), 302, "text/html", "", "https://public.example/hop-" + (++counter[0]));
        assertTrue(assertThrows(ScrapeException.class,
                () -> new SafeHttpClient(chain, mixedResolverGuard(), 2, 1024)
                        .fetchSafely(URI.create("https://public.example/hop-0")))
                .getMessage().contains("redirect limit"));
    }

    @Test
    void rejectsOversizedResponseBodyAndPropagatesTimeoutError() {
        HttpFetcher huge = uri -> new HttpResponseData(uri.toString(), 200, "text/html", "A".repeat(200));
        assertTrue(assertThrows(ScrapeException.class,
                () -> new SafeHttpClient(huge, mixedResolverGuard(), 2, 100)
                        .fetchSafely(URI.create("https://public.example/big")))
                .getMessage().contains("size limit"));

        HttpFetcher timeout = uri -> {
            throw new ScrapeException("Request timed out after 10000 ms for: " + uri);
        };
        assertTrue(assertThrows(ScrapeException.class,
                () -> new SafeHttpClient(timeout, mixedResolverGuard())
                        .fetchSafely(URI.create("https://public.example/slow")))
                .getMessage().contains("timed out"));
    }
}
