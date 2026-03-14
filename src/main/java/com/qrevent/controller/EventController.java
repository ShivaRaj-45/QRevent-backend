package com.qrevent.controller;

import com.qrevent.dto.EventRequest;
import com.qrevent.dto.ResponseDTOs.ApiResponse;
import com.qrevent.dto.ResponseDTOs.EventResponse;
import com.qrevent.dto.ResponseDTOs.EventStatsResponse;
import com.qrevent.service.EventService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    // Manual constructor (replaces Lombok)
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        EventResponse event =
                eventService.createEvent(request, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event created successfully", event));
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(
            @PathVariable Long eventId,
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        EventResponse event =
                eventService.updateEvent(eventId, request, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Event updated successfully", event)
        );
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        eventService.deleteEvent(eventId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Event deleted successfully", null)
        );
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> getEvent(
            @PathVariable Long eventId) {

        EventResponse event = eventService.getEventById(eventId);

        return ResponseEntity.ok(
                ApiResponse.success("Event retrieved", event)
        );
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> getAllPublicEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<EventResponse> events =
                eventService.getAllPublicEvents(pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Events retrieved", events)
        );
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("startTime").ascending());

        Page<EventResponse> events =
                eventService.getUpcomingEvents(pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Upcoming events retrieved", events)
        );
    }

    @GetMapping("/my-events")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> getMyEvents(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<EventResponse> events =
                eventService.getEventsByOrganizer(
                        userDetails.getUsername(),
                        pageable
                );

        return ResponseEntity.ok(
                ApiResponse.success("My events retrieved", events)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> searchEvents(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<EventResponse> events =
                eventService.searchEvents(keyword, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Search results", events)
        );
    }

    @GetMapping("/{eventId}/stats")
    public ResponseEntity<ApiResponse<EventStatsResponse>> getEventStats(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        EventStatsResponse stats =
                eventService.getEventStats(eventId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Event stats retrieved", stats)
        );
    }

    @PatchMapping("/{eventId}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelEvent(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        eventService.cancelEvent(eventId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Event cancelled", null)
        );
    }
}