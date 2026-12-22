package com.cognifyz.lab.task06.http;

import com.cognifyz.lab.task06.service.ScrapeException;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Objects;

/**
 * Defends against Server-Side Request Forgery (SSRF) by rejecting internal hostnames
 * and blocking loopback, private, link-local, metadata, multicast, CGNAT, and unique-local IPs.
 */
public class SsrfGuard {
    private final HostResolver resolver;

    public SsrfGuard() {
        this(InetAddress::getAllByName);
    }

    public SsrfGuard(HostResolver resolver) {
        this.resolver = Objects.requireNonNull(resolver, "resolver must not be null");
    }

    /**
     * Validates that the target URI's hostname and all resolved IP addresses are public.
     */
    public void validateTarget(URI uri) {
        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new ScrapeException("Target URL has no valid host.");
        }
        String normalizedHost = stripBrackets(host).toLowerCase(Locale.ROOT);
        if (isBlockedHostname(normalizedHost)) {
            throw new ScrapeException("Blocked internal hostname '" + host + "' (SSRF protection).");
        }

        InetAddress[] addresses;
        try {
            addresses = resolver.resolveAll(normalizedHost);
        } catch (UnknownHostException ex) {
            throw new ScrapeException("Host could not be resolved (check URL or network): " + host, ex);
        }

        if (addresses == null || addresses.length == 0) {
            throw new ScrapeException("Host resolved to no IP addresses: " + host);
        }
        for (InetAddress addr : addresses) {
            if (isBlockedAddress(addr)) {
                throw new ScrapeException(
                        "Blocked non-public address '" + addr.getHostAddress() + "' for host '" + host
                                + "' (SSRF protection).");
            }
        }
    }

    static boolean isBlockedHostname(String lowerHost) {
        return "localhost".equals(lowerHost)
                || lowerHost.endsWith(".localhost")
                || lowerHost.endsWith(".local")
                || lowerHost.endsWith(".internal");
    }

    static boolean isBlockedAddress(InetAddress address) {
        if (address.isLoopbackAddress()
                || address.isAnyLocalAddress()
                || address.isSiteLocalAddress()
                || address.isLinkLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }

        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            return isBlockedIpv4Bytes(bytes);
        }
        if (bytes.length == 16) {
            // Unwrap IPv4-mapped IPv6 addresses (::ffff:a.b.c.d)
            if (isIpv4MappedIpv6(bytes)) {
                byte[] ipv4 = new byte[]{bytes[12], bytes[13], bytes[14], bytes[15]};
                return isBlockedIpv4Bytes(ipv4);
            }
            // IPv6 Unique Local Address (fc00::/7)
            int firstByte = bytes[0] & 0xFF;
            if ((firstByte & 0xFE) == 0xFC) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBlockedIpv4Bytes(byte[] b) {
        int b0 = b[0] & 0xFF;
        int b1 = b[1] & 0xFF;
        // 0.0.0.0/8 (current network)
        if (b0 == 0) {
            return true;
        }
        // 10.0.0.0/8
        if (b0 == 10) {
            return true;
        }
        // 100.64.0.0/10 (Carrier-Grade NAT)
        if (b0 == 100 && b1 >= 64 && b1 <= 127) {
            return true;
        }
        // 127.0.0.0/8 (loopback)
        if (b0 == 127) {
            return true;
        }
        // 169.254.0.0/16 (link-local & cloud metadata)
        if (b0 == 169 && b1 == 254) {
            return true;
        }
        // 172.16.0.0/12
        if (b0 == 172 && b1 >= 16 && b1 <= 31) {
            return true;
        }
        // 192.168.0.0/16
        return b0 == 192 && b1 == 168;
    }

    private static boolean isIpv4MappedIpv6(byte[] b) {
        for (int i = 0; i < 10; i++) {
            if (b[i] != 0) {
                return false;
            }
        }
        return (b[10] & 0xFF) == 0xFF && (b[11] & 0xFF) == 0xFF;
    }

    private static String stripBrackets(String host) {
        if (host.startsWith("[") && host.endsWith("]")) {
            return host.substring(1, host.length() - 1);
        }
        return host;
    }
}
