package com.civicpulse.backend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController {

    private final AuthenticationService authenticationService;
    private final LoginSessionService loginSessionService;

    public SessionController(
        AuthenticationService authenticationService,
        LoginSessionService loginSessionService
    ) {
        this.authenticationService = authenticationService;
        this.loginSessionService = loginSessionService;
    }

    @PostMapping(
        value = "/api/auth/login",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> login(
        @Valid @RequestBody LoginRequest body,
        BindingResult validation,
        HttpServletRequest request
    ) throws SQLException {
        if (validation.hasErrors()) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid login details.")
            );
        }

        var result = authenticationService.authenticate(
            body.email().toLowerCase(Locale.ROOT),
            body.password()
        );

        if (result.isEmpty()) {
            return ResponseEntity.status(401).body(
                Map.of("message", "Invalid email or password.")
            );
        }

        var user = result.orElseThrow();
        loginSessionService.start(request, user);

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(user);
    }

    @GetMapping("/api/auth/me")
    public ResponseEntity<?> currentUser(HttpServletRequest request) {
        var result = loginSessionService.currentUser(request);

        if (result.isEmpty()) {
            return ResponseEntity.status(401)
                .cacheControl(CacheControl.noStore())
                .body(Map.of("message", "Not signed in."));
        }

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(result.orElseThrow());
    }
    @PostMapping(
    value = "/api/auth/logout",
    consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        loginSessionService.end(request);

        return ResponseEntity.noContent()
            .cacheControl(CacheControl.noStore())
            .build();
    }
}