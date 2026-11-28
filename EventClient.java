package com.example.bookingservice.client;

import com.example.bookingservice.dto.EventResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "event-service")
public interface EventClient {

    @GetMapping("/api/events/{eventId}")
    EventResponse getEventById(@PathVariable("eventId") Long eventId);

    @org.springframework.web.bind.annotation.PostMapping("/api/events/{eventId}/reservations")
    void reserve(@PathVariable("eventId") Long eventId, @RequestBody SeatsRequest request);

    @org.springframework.web.bind.annotation.PostMapping("/api/events/{eventId}/releases")
    void release(@PathVariable("eventId") Long eventId, @RequestBody SeatsRequest request);

    class SeatsRequest {
        private int seats;
        public SeatsRequest() {}
        public SeatsRequest(int seats) { this.seats = seats; }
        public int getSeats() { return seats; }
        public void setSeats(int seats) { this.seats = seats; }
    }
}
