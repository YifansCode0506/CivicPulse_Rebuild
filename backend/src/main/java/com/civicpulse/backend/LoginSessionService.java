package com.civicpulse.backend;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class LoginSessionService {

    private static final String USER_ATTRIBUTE = "authenticatedUser";

    public void start(
        HttpServletRequest request,
        AuthenticatedUser user
    ) {
        var previousSession = request.getSession(false);
        if (previousSession != null) {
            previousSession.invalidate();
        }

        var session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute(USER_ATTRIBUTE, user);
    }

    public Optional<AuthenticatedUser> currentUser(
        HttpServletRequest request
    ) {
        var session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }

        Object value = session.getAttribute(USER_ATTRIBUTE);
        if (value instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }

        return Optional.empty();
    }

    public void end(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}