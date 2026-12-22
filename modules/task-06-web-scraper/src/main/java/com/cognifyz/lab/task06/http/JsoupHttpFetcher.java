package com.cognifyz.lab.task06.http;

import com.cognifyz.lab.task06.service.ScrapeException;
import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;

/**
 * Single-hop Jsoup HTTP client with redirects disabled so {@link SafeHttpClient} validates every hop.
 */
public class JsoupHttpFetcher implements HttpFetcher {
    public static final String USER_AGENT =
            "CognifyzDeveloperLabScraper/1.0 (Java Jsoup; educational internship project)";
    public static final int DEFAULT_TIMEOUT_MS = 10_000;

    private final String userAgent;
    private final int timeoutMs;
    private final int maxBodyBytes;

    public JsoupHttpFetcher() {
        this(USER_AGENT, DEFAULT_TIMEOUT_MS, SafeHttpClient.DEFAULT_MAX_BODY_BYTES);
    }

    public JsoupHttpFetcher(String userAgent, int timeoutMs, int maxBodyBytes) {
        this.userAgent = userAgent;
        this.timeoutMs = timeoutMs;
        this.maxBodyBytes = maxBodyBytes;
    }

    @Override
    public HttpResponseData get(URI uri) {
        try {
            Connection.Response response = Jsoup.connect(uri.toString())
                    .userAgent(userAgent)
                    .timeout(timeoutMs)
                    .maxBodySize(maxBodyBytes)
                    .followRedirects(false)
                    .ignoreHttpErrors(true)
                    .ignoreContentType(true)
                    .execute();

            String finalUrl = response.url() != null ? response.url().toString() : uri.toString();
            String body = response.body() != null ? response.body() : "";
            String location = response.header("Location");
            return new HttpResponseData(finalUrl, response.statusCode(), response.contentType(), body, location);
        } catch (UnknownHostException ex) {
            throw new ScrapeException("Host could not be resolved (check URL or network): " + uri.getHost(), ex);
        } catch (SocketTimeoutException ex) {
            throw new ScrapeException("Request timed out after " + timeoutMs + " ms for: " + uri, ex);
        } catch (IOException ex) {
            throw new ScrapeException("Network error while fetching '" + uri + "': " + ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            throw new ScrapeException("Invalid request URL '" + uri + "': " + ex.getMessage(), ex);
        }
    }
}
