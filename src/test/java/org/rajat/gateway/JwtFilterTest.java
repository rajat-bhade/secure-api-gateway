package org.rajat.gateway;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

class JwtFilterTest {

    private final JwtService jwt = new JwtService("a".repeat(32), 30);
    private final UserDetailsService users = username -> {
        if ("rajat".equals(username)) {
            return new User("rajat", "hashed-password", User.Role.USER);
        }
        throw new UsernameNotFoundException("User not found");
    };
    private final JwtFilter filter = new JwtFilter(jwt, users);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void setsAuthenticationForValidToken() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/me");
        req.addHeader("Authorization", "Bearer " + jwt.createToken("rajat"));

        filter.doFilter(req, new MockHttpServletResponse(), new MockFilterChain());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("rajat", auth.getName());
    }

    @Test
    void leavesContextEmptyForInvalidToken() throws Exception {
        String forged = new JwtService("b".repeat(32), 30).createToken("rajat");
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/me");
        req.addHeader("Authorization", "Bearer " + forged);

        filter.doFilter(req, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void leavesContextEmptyForDeletedUser() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/me");
        req.addHeader("Authorization", "Bearer " + jwt.createToken("ghost"));

        filter.doFilter(req, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
