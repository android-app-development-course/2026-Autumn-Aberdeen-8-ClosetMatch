package com.closetmatch.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceAddressTest {
    @Test fun acceptsConfiguredLocalAndTunnelAddresses() {
        listOf(
            "http://10.0.2.2:3000",
            "http://192.168.1.103:3000",
            "http://172.16.0.1:3000",
            "http://172.31.255.254:3000",
            "https://demo.loca.lt",
            "https://demo.localtunnel.me",
            "https://demo.trycloudflare.com"
        ).forEach { assertTrue(it, validService(it)) }
    }

    @Test fun rejectsInvalidServiceOrigins() {
        listOf(
            "", "http://192.168.1.1:8080", "http://172.32.0.1:3000",
            "http://10.1.2.300:3000", "http://example.com:3000",
            "https://demo.loca.lt/path", "https://demo.loca.lt?test",
            "https://demo.loca.lt.example.com"
        ).forEach { assertFalse(it, validService(it)) }
    }
}
