package com.qrevent.service;

import com.qrevent.dto.EventRequest;
import com.qrevent.dto.ResponseDTOs.EventResponse;
import com.qrevent.dto.ResponseDTOs.EventStatsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventService {

    EventResponse createEvent(EventRequest request, String organizerEmail);

    EventResponse updateEvent(Long eventId, EventRequest request, String organizerEmail);

    void deleteEvent(Long eventId, String organizerEmail);

    EventResponse getEventById(Long eventId);

    Page<EventResponse> getAllPublicEvents(Pageable pageable);

    Page<EventResponse> getUpcomingEvents(Pageable pageable);

    Page<EventResponse> getEventsByOrganizer(String organizerEmail, Pageable pageable);

    Page<EventResponse> searchEvents(String keyword, Pageable pageable);

    EventStatsResponse getEventStats(Long eventId, String organizerEmail);

    void cancelEvent(Long eventId, String organizerEmail);
}
