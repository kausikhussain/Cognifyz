package com.cognifyz.lab.task06.http;

import java.net.URI;

/**
 * Single-hop HTTP GET abstraction so tests can run deterministically without live network calls.
 */
public interface HttpFetcher {
    HttpResponseData get(URI uri);
}
