package com.cognifyz.lab.task06.http;

import com.cognifyz.lab.task06.service.ScrapeException;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Fetches and caches {@code robots.txt} policies per origin via {@link SafeHttpClient}.
 */
public class RobotsTxtChecker {
    private final SafeHttpClient httpClient;
    private final String userAgentToken;
    private final Map<String, RobotsTxtPolicy> cache = new HashMap<>();

    public RobotsTxtChecker(SafeHttpClient httpClient, String userAgentToken) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
        this.userAgentToken = userAgentToken == null ? "" : userAgentToken;
    }

    public CheckResult check(URI target) {
        URI robotsUri = UrlValidator.robotsTxtUriFor(target);
        String originKey = robotsUri.toString();

        RobotsTxtPolicy policy = cache.get(originKey);
        String note = null;
        if (policy == null) {
            try {
                HttpResponseData response = httpClient.fetchSafely(robotsUri);
                if (response.isSuccess()) {
                    policy = RobotsTxtPolicy.parse(response.body(), userAgentToken);
                    note = "robots.txt loaded from " + robotsUri;
                } else if (response.statusCode() == 404 || response.statusCode() == 410) {
                    policy = RobotsTxtPolicy.allowAll();
                    note = "No robots.txt found (HTTP " + response.statusCode() + "); proceeding politely.";
                } else {
                    policy = RobotsTxtPolicy.allowAll();
                    note = "robots.txt returned HTTP " + response.statusCode() + "; proceeding cautiously.";
                }
            } catch (ScrapeException ex) {
                policy = RobotsTxtPolicy.allowAll();
                note = "robots.txt unavailable (" + ex.getMessage() + "); proceeding cautiously.";
            }
            cache.put(originKey, policy);
        }

        String path = target.getRawPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        if (target.getRawQuery() != null && !target.getRawQuery().isEmpty()) {
            path = path + "?" + target.getRawQuery();
        }
        return new CheckResult(policy.isAllowed(path), note);
    }

    public record CheckResult(boolean allowed, String note) {
    }
}
