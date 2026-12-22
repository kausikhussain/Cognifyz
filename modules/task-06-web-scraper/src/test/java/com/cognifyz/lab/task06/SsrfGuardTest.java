package com.cognifyz.lab.task06;

import com.cognifyz.lab.task06.http.SsrfGuard;
import com.cognifyz.lab.task06.service.ScrapeException;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SsrfGuardTest {

    @Test
    void blocksLocalhostAndInternalHostnamesBeforeDns() {
        SsrfGuard guard = new SsrfGuard(host -> {
            throw new AssertionError("Should reject hostname before DNS lookup: " + host);
        });
        assertThrows(ScrapeException.class, () -> guard.validateTarget(URI.create("http://localhost/admin")));
        assertThrows(ScrapeException.class, () -> guard.validateTarget(URI.create("http://app.localhost/")));
        assertThrows(ScrapeException.class, () -> guard.validateTarget(URI.create("http://printer.local/")));
        assertThrows(ScrapeException.class, () -> guard.validateTarget(URI.create("http://meta.internal/")));
    }

    @Test
    void blocksPrivateLoopbackLinkLocalCgnatMulticastAndUniqueLocalIps() {
        String[] blockedIps = {
                "127.0.0.1",
                "10.0.0.1",
                "172.16.0.5",
                "192.168.1.10",
                "169.254.169.254",
                "100.64.0.1",
                "0.0.0.0",
                "224.0.0.1",
                "::1",
                "fe80::1",
                "fc00::1",
                "::ffff:127.0.0.1"
        };
        for (String ip : blockedIps) {
            SsrfGuard guard = new SsrfGuard(host -> new InetAddress[]{InetAddress.getByName(ip)});
            assertThrows(ScrapeException.class,
                    () -> guard.validateTarget(URI.create("https://example.org/")),
                    "Should block IP " + ip);
        }
    }

    @Test
    void allowsPublicIpAndPropagatesUnknownHostAsScrapeException() {
        SsrfGuard publicGuard = new SsrfGuard(host -> new InetAddress[]{InetAddress.getByName("93.184.216.34")});
        assertDoesNotThrow(() -> publicGuard.validateTarget(URI.create("https://example.org/")));

        SsrfGuard unknownGuard = new SsrfGuard(host -> {
            throw new UnknownHostException(host);
        });
        assertThrows(ScrapeException.class, () -> unknownGuard.validateTarget(URI.create("https://unknown.invalid/")));
    }
}
