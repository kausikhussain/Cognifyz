package com.cognifyz.lab.task06.http;

import com.cognifyz.lab.task06.service.ScrapeException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Validates HTTP/HTTPS URLs and resolves relative redirect targets safely.
 */
public final class UrlValidator {
    private UrlValidator() {
    }

    public static URI validateHttpUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new ScrapeException("URL cannot be blank.");
        }
        String trimmed = rawUrl.trim();
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException ex) {
            throw new ScrapeException("Invalid URL syntax: " + trimmed, ex);
        }

        String scheme = uri.getScheme();
        if (scheme == null) {
            throw new ScrapeException("URL must include http:// or https:// scheme: " + trimmed);
        }
        String lowerScheme = scheme.toLowerCase(Locale.ROOT);
        if (!"http".equals(lowerScheme) && !"https".equals(lowerScheme)) {
            throw new ScrapeException("Unsupported URL scheme '" + scheme + "'. Only http and https are allowed.");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new ScrapeException("URL must include a valid host name: " + trimmed);
        }
        if (uri.getRawUserInfo() != null) {
            throw new ScrapeException("URLs containing embedded credentials are not allowed.");
        }
        return uri;
    }

    /**
     * Resolves a redirect {@code Location} header relative to the current URI and validates it.
     */
    public static URI resolveAndValidateRedirect(URI currentUri, String locationHeader) {
        if (locationHeader == null || locationHeader.isBlank()) {
            throw new ScrapeException("Redirect response missing Location header from: " + currentUri);
        }
        URI resolved;
        try {
            resolved = currentUri.resolve(locationHeader.trim());
        } catch (IllegalArgumentException ex) {
            throw new ScrapeException("Malformed redirect Location '" + locationHeader + "'", ex);
        }
        return validateHttpUrl(resolved.toString());
    }

    public static URI robotsTxtUriFor(URI target) {
        try {
            return new URI(target.getScheme(), null, target.getHost(), target.getPort(), "/robots.txt", null, null);
        } catch (URISyntaxException ex) {
            throw new ScrapeException("Could not build robots.txt URL for: " + target, ex);
        }
    }
}
