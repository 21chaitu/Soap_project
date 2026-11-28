package com.example.eventservice.controller;

import com.example.eventservice.entity.Event;
import com.example.eventservice.service.EventService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Create Event
    @PostMapping
    public ResponseEntity<Event> createEvent(@Valid @RequestBody Event event) {
        Event createdEvent = eventService.createEvent(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEvent);
    }

    // Get All Events
    @GetMapping
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Get Event by ID
    @GetMapping("/{eventId}")
    public ResponseEntity<Event> getEventById(@PathVariable Long eventId) {
        return eventService.getEventById(eventId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update Event
    @PutMapping("/{eventId}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody Event event) {

        return ResponseEntity.ok(
                eventService.updateEvent(eventId, event)
        );
    }

    // Delete Event
    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{eventId}/reservations")
    public ResponseEntity<Map<String, String>> reserve(@PathVariable Long eventId, @RequestBody SeatRequest request) {
        eventService.reserveSeats(eventId, request.getSeats());
        return ResponseEntity.ok(Map.of("status", "RESERVED"));
    }

    @PostMapping("/{eventId}/releases")
    public ResponseEntity<Map<String, String>> release(@PathVariable Long eventId, @RequestBody SeatRequest request) {
        eventService.releaseSeats(eventId, request.getSeats());
        return ResponseEntity.ok(Map.of("status", "RELEASED"));
    }

    public static class SeatRequest {
        private int seats;
        public int getSeats() { return seats; }
        public void setSeats(int seats) { this.seats = seats; }
    }
}
