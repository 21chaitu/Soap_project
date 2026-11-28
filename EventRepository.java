package com.example.eventservice.repository;

import com.example.eventservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface EventRepository extends JpaRepository<Event, Long> {
    @Modifying
    @Transactional
    @Query("update Event e set e.availableSeats = e.availableSeats - :count where e.eventId = :id and e.availableSeats >= :count")
    int reserveSeats(@Param("id") Long id, @Param("count") int count);

    @Modifying
    @Transactional
    @Query("update Event e set e.availableSeats = e.availableSeats + :count where e.eventId = :id and e.availableSeats + :count <= e.totalSeats")
    int releaseSeats(@Param("id") Long id, @Param("count") int count);
}
