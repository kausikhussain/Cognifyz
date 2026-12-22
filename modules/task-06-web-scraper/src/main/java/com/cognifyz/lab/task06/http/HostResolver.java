package com.cognifyz.lab.task06.http;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Abstraction for DNS resolution so SSRF protections can be unit tested deterministically offline.
 */
@FunctionalInterface
public interface HostResolver {
    InetAddress[] resolveAll(String host) throws UnknownHostException;
}
