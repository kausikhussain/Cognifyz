package com.cognifyz.lab.task06.http;

import java.util.Locale;

/**
 * Immutable HTTP response summary including redirect location support.
 */
public record HttpResponseData(
        String finalUrl,
        int statusCode,
        String contentType,
        String body,
        String locationHeader
) {
    public HttpResponseData(String finalUrl, int statusCode, String contentType, String body) {
        this(finalUrl, statusCode, contentType, body, null);
    }

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    public boolean isRedirect() {
        return statusCode == 301 || statusCode == 302 || statusCode == 303
                || statusCode == 307 || statusCode == 308;
    }

    public boolean isHtml() {
        if (contentType == null) {
            return false;
        }
        String lower = contentType.toLowerCase(Locale.ROOT);
        return lower.contains("text/html") || lower.contains("application/xhtml+xml");
    }
}
