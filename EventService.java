package com.example.eventservice.service;

import com.example.eventservice.entity.Event;
import com.example.eventservice.repository.EventRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public Event createEvent(Event event) {
        event.setAvailableSeats(event.getTotalSeats());
        return eventRepository.save(event);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Optional<Event> getEventById(Long eventId) {
        return eventRepository.findById(eventId);
    }

    public Event updateEvent(Long eventId, Event event) {

        Event existingEvent = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        existingEvent.setEventName(event.getEventName());
        existingEvent.setLocation(event.getLocation());
        existingEvent.setEventDate(event.getEventDate());
        int bookedSeats = existingEvent.getTotalSeats() - existingEvent.getAvailableSeats();
        if (bookedSeats > event.getTotalSeats()) {
            throw new IllegalArgumentException("Total seats cannot be less than seats already booked");
        }
        existingEvent.setTotalSeats(event.getTotalSeats());
        existingEvent.setAvailableSeats(event.getTotalSeats() - bookedSeats);

        return eventRepository.save(existingEvent);
    }

    public void deleteEvent(Long eventId) {
        eventRepository.deleteById(eventId);
    }

    public void reserveSeats(Long eventId, int count) {
        if (count < 1 || eventRepository.reserveSeats(eventId, count) == 0) {
            throw new IllegalArgumentException("Event not found or insufficient seats");
        }
    }

    public void releaseSeats(Long eventId, int count) {
        if (count < 1 || eventRepository.releaseSeats(eventId, count) == 0) {
            throw new IllegalArgumentException("Could not release seats");
        }
    }
}
