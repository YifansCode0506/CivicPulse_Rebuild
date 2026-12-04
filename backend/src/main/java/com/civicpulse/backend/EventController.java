package com.civicpulse.backend;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    @GetMapping("/api/events")
    public List<CommunityEvent> getEvents() {
        return List.of(
            new CommunityEvent(
                1L,
                "Weekend Park Cleanup",
                "Central Park"
            ),
            new CommunityEvent(
                2L,
                "Neighbourhood Book Swap",
                "Community Library"
            )
        );
    }
}