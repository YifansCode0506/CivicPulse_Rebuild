package com.civicpulse.backend;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSessionServiceTest {

    @Test
    void doesNotCreateSessionForAnonymousRequest() {
        var service = new LoginSessionService();
        var request = new MockHttpServletRequest();

        assertTrue(service.currentUser(request).isEmpty());
        assertNull(request.getSession(false));

        service.end(request);

        assertNull(request.getSession(false));
    }

    @Test
    void remembersUserAndClearsSessionOnLogout() {
        var service = new LoginSessionService();
        var request = new MockHttpServletRequest();

        var previousSession = new MockHttpSession();
        String previousId = previousSession.getId();
        request.setSession(previousSession);

        var user = new AuthenticatedUser(
            1L,
            "learner@example.com",
            "USER"
        );

        service.start(request, user);

        var session = request.getSession(false);
        assertNotNull(session);
        assertTrue(previousSession.isInvalid());
        assertNotEquals(previousId, session.getId());
        assertEquals(1800, session.getMaxInactiveInterval());

        var nextRequest = new MockHttpServletRequest();
        nextRequest.setSession(session);

        assertEquals(
            user,
            service.currentUser(nextRequest).orElseThrow()
        );

        service.end(nextRequest);

        assertTrue(service.currentUser(nextRequest).isEmpty());
        assertTrue(service.currentUser(request).isEmpty());
        assertNull(nextRequest.getSession(false));

        service.end(nextRequest);
    }
}