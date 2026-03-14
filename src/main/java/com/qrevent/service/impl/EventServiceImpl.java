package com.qrevent.service.impl;

import com.qrevent.dto.EventRequest;
import com.qrevent.dto.ResponseDTOs.EventResponse;
import com.qrevent.dto.ResponseDTOs.EventStatsResponse;
import com.qrevent.exception.ResourceNotFoundException;
import com.qrevent.model.Event;
import com.qrevent.model.User;
import com.qrevent.repository.EventRepository;
import com.qrevent.repository.RegistrationRepository;
import com.qrevent.repository.UserRepository;
import com.qrevent.service.EventService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventServiceImpl(
            EventRepository eventRepository,
            UserRepository userRepository,
            RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    @Override
    @Transactional
    public EventResponse createEvent(EventRequest request, String organizerEmail) {

        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setCapacity(request.getCapacity());
        event.setPublic(request.isPublic());
        event.setImageUrl(request.getImageUrl());
        event.setOrganizer(organizer);

        Event saved = eventRepository.save(event);

        return EventResponse.fromEvent(saved);
    }

    @Override
    @Transactional
    public EventResponse updateEvent(Long eventId, EventRequest request, String organizerEmail) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new SecurityException("Not allowed to update this event");
        }

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setCapacity(request.getCapacity());
        event.setPublic(request.isPublic());
        event.setImageUrl(request.getImageUrl());

        Event updated = eventRepository.save(event);

        return EventResponse.fromEvent(updated);
    }

    @Override
    @Transactional
    public void deleteEvent(Long eventId, String organizerEmail) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new SecurityException("Not allowed to delete this event");
        }

        eventRepository.delete(event);
    }

    @Override
    public EventResponse getEventById(Long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        return EventResponse.fromEvent(event);
    }

    @Override
    public Page<EventResponse> getAllPublicEvents(Pageable pageable) {

        return eventRepository.findByIsPublicTrue(pageable)
                .map(EventResponse::fromEvent);
    }

    @Override
    public Page<EventResponse> getUpcomingEvents(Pageable pageable) {

        return eventRepository.findUpcomingPublicEvents(LocalDateTime.now(), pageable)
                .map(EventResponse::fromEvent);
    }

    @Override
    public Page<EventResponse> getEventsByOrganizer(String organizerEmail, Pageable pageable) {

        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return eventRepository.findByOrganizerId(organizer.getId(), pageable)
                .map(EventResponse::fromEvent);
    }

    @Override
    public Page<EventResponse> searchEvents(String keyword, Pageable pageable) {

        return eventRepository.searchEvents(keyword, pageable)
                .map(EventResponse::fromEvent);
    }

    @Override
    public EventStatsResponse getEventStats(Long eventId, String organizerEmail) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        long totalRegistrations = registrationRepository.countConfirmedByEventId(eventId);
        long totalCheckedIn = registrationRepository.countCheckedInByEventId(eventId);

        double rate = totalRegistrations == 0 ? 0 :
                ((double) totalCheckedIn / totalRegistrations) * 100;

        EventStatsResponse stats = new EventStatsResponse();
        stats.setEventId(eventId);
        stats.setEventTitle(event.getTitle());
        stats.setTotalCapacity(event.getCapacity());
        stats.setTotalRegistrations(totalRegistrations);
        stats.setTotalCheckedIn(totalCheckedIn);
        stats.setPendingCheckIn(totalRegistrations - totalCheckedIn);
        stats.setCheckInRate(rate);

        return stats;
    }

    @Override
    public void cancelEvent(Long eventId, String organizerEmail) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        event.setStatus(Event.EventStatus.CANCELLED);

        eventRepository.save(event);
    }
}