package com.cognifyz.lab.task06.http;

import com.cognifyz.lab.task06.service.ScrapeException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Enforces SSRF protection, manual redirect limits/re-validation, and maximum response size
 * around any single-hop {@link HttpFetcher}.
 */
public class SafeHttpClient {
    public static final int DEFAULT_MAX_REDIRECTS = 5;
    public static final int DEFAULT_MAX_BODY_BYTES = 2 * 1024 * 1024;

    private final HttpFetcher fetcher;
    private final SsrfGuard ssrfGuard;
    private final int maxRedirects;
    private final int maxBodyBytes;

    public SafeHttpClient(HttpFetcher fetcher, SsrfGuard ssrfGuard) {
        this(fetcher, ssrfGuard, DEFAULT_MAX_REDIRECTS, DEFAULT_MAX_BODY_BYTES);
    }

    public SafeHttpClient(HttpFetcher fetcher, SsrfGuard ssrfGuard, int maxRedirects, int maxBodyBytes) {
        this.fetcher = Objects.requireNonNull(fetcher, "fetcher must not be null");
        this.ssrfGuard = Objects.requireNonNull(ssrfGuard, "ssrfGuard must not be null");
        this.maxRedirects = Math.max(0, maxRedirects);
        this.maxBodyBytes = Math.max(1, maxBodyBytes);
    }

    /**
     * Fetches {@code initialUri} after verifying SSRF safety on the initial URI and every redirect hop.
     */
    public HttpResponseData fetchSafely(URI initialUri) {
        URI current = UrlValidator.validateHttpUrl(initialUri.toString());
        Set<String> visited = new HashSet<>();

        for (int hops = 0; hops <= maxRedirects; hops++) {
            ssrfGuard.validateTarget(current);
            if (!visited.add(current.toString())) {
                throw new ScrapeException("Redirect loop detected while fetching: " + current);
            }

            HttpResponseData response = fetcher.get(current);
            if (response.isRedirect()) {
                if (hops == maxRedirects) {
                    throw new ScrapeException("Exceeded maximum redirect limit (" + maxRedirects + ").");
                }
                current = UrlValidator.resolveAndValidateRedirect(current, response.locationHeader());
                continue;
            }

            String body = response.body() == null ? "" : response.body();
            int bodyBytes = body.getBytes(StandardCharsets.UTF_8).length;
            if (bodyBytes > maxBodyBytes) {
                throw new ScrapeException(
                        "Response body exceeded size limit of " + maxBodyBytes + " bytes (got " + bodyBytes + ").");
            }
            return response;
        }

        throw new ScrapeException("Exceeded maximum redirect limit (" + maxRedirects + ").");
    }
}
