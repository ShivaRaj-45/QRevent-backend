package com.qrevent.controller;

import com.qrevent.dto.ResponseDTOs.ApiResponse;
import com.qrevent.dto.ResponseDTOs.RegistrationResponse;
import com.qrevent.service.RegistrationService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    // Manual constructor (replaces Lombok)
    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/events/{eventId}")
    public ResponseEntity<ApiResponse<RegistrationResponse>> registerForEvent(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        RegistrationResponse registration =
                registrationService.registerForEvent(eventId, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Successfully registered for event", registration));
    }

    @DeleteMapping("/{registrationId}")
    public ResponseEntity<ApiResponse<Void>> cancelRegistration(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        registrationService.cancelRegistration(registrationId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Registration cancelled", null)
        );
    }

    @GetMapping("/{registrationId}")
    public ResponseEntity<ApiResponse<RegistrationResponse>> getRegistration(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        RegistrationResponse registration =
                registrationService.getRegistrationById(registrationId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Registration retrieved", registration)
        );
    }

    @GetMapping("/my-registrations")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getMyRegistrations(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<RegistrationResponse> registrations =
                registrationService.getUserRegistrations(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("My registrations retrieved", registrations)
        );
    }

    @GetMapping("/events/{eventId}")
    public ResponseEntity<ApiResponse<Page<RegistrationResponse>>> getEventRegistrations(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("registeredAt").descending());

        Page<RegistrationResponse> registrations;

        if (search != null && !search.isBlank()) {

            registrations = registrationService.searchEventRegistrations(
                    eventId,
                    search,
                    userDetails.getUsername(),
                    pageable
            );

        } else {

            registrations = registrationService.getEventRegistrations(
                    eventId,
                    userDetails.getUsername(),
                    pageable
            );
        }

        return ResponseEntity.ok(
                ApiResponse.success("Event registrations retrieved", registrations)
        );
    }

    @GetMapping("/events/{eventId}/status")
    public ResponseEntity<ApiResponse<Boolean>> checkRegistrationStatus(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean isRegistered =
                registrationService.isUserRegistered(eventId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Registration status", isRegistered)
        );
    }
}