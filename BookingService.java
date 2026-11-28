package com.example.bookingservice.service;

import com.example.bookingservice.client.EventClient;
import com.example.bookingservice.dto.EventResponse;
import com.example.bookingservice.entity.Booking;
import com.example.bookingservice.repository.BookingRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventClient eventClient;

    public BookingService(
            BookingRepository bookingRepository,
            EventClient eventClient) {

        this.bookingRepository = bookingRepository;
        this.eventClient = eventClient;
    }

    // Create a new booking
    public Booking createBooking(Booking booking) {
        if (booking.getEventId() == null || booking.getUserId() == null || booking.getSeatsBooked() == null || booking.getSeatsBooked() < 1) {
            throw new IllegalArgumentException("userId, eventId and a positive seatsBooked value are required");
        }
        eventClient.getEventById(booking.getEventId());
        eventClient.reserve(booking.getEventId(), new EventClient.SeatsRequest(booking.getSeatsBooked()));
        booking.setBookingStatus("CONFIRMED");
        try {
            return bookingRepository.save(booking);
        } catch (RuntimeException ex) {
            eventClient.release(booking.getEventId(), new EventClient.SeatsRequest(booking.getSeatsBooked()));
            throw ex;
        }
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get booking by ID
    public Optional<Booking> getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId);
    }

    // Cancel booking
    @Transactional
    public Booking cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if ("CANCELLED".equals(booking.getBookingStatus())) return booking;
        eventClient.release(booking.getEventId(), new EventClient.SeatsRequest(booking.getSeatsBooked()));
        booking.setBookingStatus("CANCELLED");

        return bookingRepository.save(booking);
    }
    public void deleteBooking(Long bookingId) {

        bookingRepository.deleteById(bookingId);
    }
}
