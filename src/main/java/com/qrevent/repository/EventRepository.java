package com.qrevent.repository;

import com.qrevent.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findByIsPublicTrue(Pageable pageable);

    Page<Event> findByOrganizerId(Long organizerId, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.isPublic = true AND e.status = com.qrevent.model.Event$EventStatus.UPCOMING AND e.startTime > :now")
    Page<Event> findUpcomingPublicEvents(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.isPublic = true AND " +
           "(LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(e.location) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Event> searchEvents(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = com.qrevent.model.Event$EventStatus.UPCOMING AND e.startTime BETWEEN :start AND :end")
    List<Event> findEventsStartingBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    long countByOrganizerId(Long organizerId);
}
