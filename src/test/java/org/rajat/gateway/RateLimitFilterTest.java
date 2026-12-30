package org.rajat.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitFilterTest {

    @Test
    void blocksAuthRequestsAfterFivePerMinuteFromSameIp() throws Exception {
        RateLimitFilter filter = new RateLimitFilter();

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse res = invoke(filter, "/auth/login", "10.0.0.1");
            assertEquals(200, res.getStatus());
        }

        MockHttpServletResponse blocked = invoke(filter, "/auth/login", "10.0.0.1");
        assertEquals(429, blocked.getStatus());
        assertEquals("application/json", blocked.getContentType());
        assertTrue(blocked.getContentAsString().contains("Too many requests"));
    }

    @Test
    void tracksIpsAndAuthBucketSeparately() throws Exception {
        RateLimitFilter filter = new RateLimitFilter();

        for (int i = 0; i < 5; i++) {
            invoke(filter, "/auth/login", "10.0.0.2");
        }
        assertEquals(429, invoke(filter, "/auth/login", "10.0.0.2").getStatus());

        assertEquals(200, invoke(filter, "/auth/login", "10.0.0.3").getStatus());
        assertEquals(200, invoke(filter, "/api/me", "10.0.0.2").getStatus());
    }

    private MockHttpServletResponse invoke(RateLimitFilter filter, String path, String ip) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", path);
        req.setServletPath(path);
        req.setRemoteAddr(ip);
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        return res;
    }
}
