package com.qrevent.controller;

import com.qrevent.dto.CheckInRequest;
import com.qrevent.dto.ResponseDTOs.ApiResponse;
import com.qrevent.dto.ResponseDTOs.CheckInResponse;
import com.qrevent.dto.ResponseDTOs.RegistrationResponse;
import com.qrevent.service.CheckInService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    private final CheckInService checkInService;

    // Manual constructor instead of Lombok
    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    /**
     * Scan QR code and process check-in (requires ORGANIZER or ADMIN role)
     */
    @PostMapping("/scan")
    public ResponseEntity<ApiResponse<CheckInResponse>> processCheckIn(
            @Valid @RequestBody CheckInRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        CheckInResponse response =
                checkInService.processCheckIn(request, userDetails.getUsername());

        String message =
                response.isSuccess() ? "Check-in processed" : "Check-in failed";

        return ResponseEntity.ok(
                ApiResponse.success(message, response)
        );
    }

    /**
     * Public endpoint to verify a QR token
     */
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<CheckInResponse>> verifyToken(
            @RequestParam String token) {

        CheckInResponse response =
                checkInService.verifyQrToken(token);

        return ResponseEntity.ok(
                ApiResponse.success("Token verification complete", response)
        );
    }

    /**
     * Manual check-in by registration ID
     */
    @PostMapping("/manual/{registrationId}")
    public ResponseEntity<ApiResponse<CheckInResponse>> manualCheckIn(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        CheckInResponse response =
                checkInService.manualCheckIn(registrationId, userDetails.getUsername());

        String message =
                response.isSuccess() ? "Manual check-in successful" : "Manual check-in failed";

        return ResponseEntity.ok(
                ApiResponse.success(message, response)
        );
    }

    /**
     * Get all checked-in attendees for an event
     */
    @GetMapping("/events/{eventId}/attendees")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> getCheckedInAttendees(
            @PathVariable Long eventId,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<RegistrationResponse> attendees =
                checkInService.getCheckedInAttendees(eventId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Checked-in attendees retrieved", attendees)
        );
    }

    /**
     * Undo a check-in
     */
    @DeleteMapping("/undo/{registrationId}")
    public ResponseEntity<ApiResponse<Void>> undoCheckIn(
            @PathVariable Long registrationId,
            @AuthenticationPrincipal UserDetails userDetails) {

        checkInService.undoCheckIn(registrationId, userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Check-in undone successfully", null)
        );
    }
}