package com.qrevent.service.impl;

import com.qrevent.dto.ResponseDTOs.RegistrationResponse;
import com.qrevent.exception.ResourceNotFoundException;
import com.qrevent.model.Event;
import com.qrevent.model.Registration;
import com.qrevent.model.User;
import com.qrevent.repository.EventRepository;
import com.qrevent.repository.RegistrationRepository;
import com.qrevent.repository.UserRepository;
import com.qrevent.service.RegistrationService;
import com.qrevent.util.QRCodeGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationServiceImpl.class);

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final QRCodeGenerator qrCodeGenerator;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository,
                                   EventRepository eventRepository,
                                   UserRepository userRepository,
                                   QRCodeGenerator qrCodeGenerator) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.qrCodeGenerator = qrCodeGenerator;
    }

    @Override
    @Transactional
    public RegistrationResponse registerForEvent(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        // Check for duplicate registration
        if (registrationRepository.existsByUserIdAndEventId(user.getId(), eventId)) {
            throw new IllegalStateException("You are already registered for this event");
        }

        // Check event status
        if (event.getStatus() == Event.EventStatus.CANCELLED) {
            throw new IllegalStateException("This event has been cancelled");
        }
        if (event.getStatus() == Event.EventStatus.COMPLETED) {
            throw new IllegalStateException("This event has already ended");
        }

        // Check capacity
        if (!event.hasCapacity()) {
            throw new IllegalStateException("This event is fully booked");
        }

        // Generate QR code
        String qrToken = qrCodeGenerator.generateQrToken();
        String qrCodeBase64 = qrCodeGenerator.generateQrCodeBase64(qrToken);

        Registration registration = Registration.builder()
                .user(user)
                .event(event)
                .qrToken(qrToken)
                .qrCode(qrCodeBase64)
                .status(Registration.RegistrationStatus.CONFIRMED)
                .build();

        registration = registrationRepository.save(registration);
        log.info("User {} registered for event id={}", userEmail, eventId);
        return RegistrationResponse.fromRegistration(registration);
    }

    @Override
    @Transactional
    public void cancelRegistration(Long registrationId, String userEmail) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + registrationId));

        if (!registration.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to cancel this registration");
        }

        if (registration.isCheckedIn()) {
            throw new IllegalStateException("Cannot cancel a registration that has already checked in");
        }

        registration.setStatus(Registration.RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
        log.info("Registration {} cancelled by {}", registrationId, userEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationResponse getRegistrationById(Long registrationId, String userEmail) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + registrationId));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Allow owner or event organizer or admin
        boolean isOwner = registration.getUser().getEmail().equals(userEmail);
        boolean isOrganizer = registration.getEvent().getOrganizer().getEmail().equals(userEmail);
        boolean isAdmin = user.getRole() == User.Role.ADMIN;

        if (!isOwner && !isOrganizer && !isAdmin) {
            throw new SecurityException("You are not authorized to view this registration");
        }

        return RegistrationResponse.fromRegistration(registration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponse> getUserRegistrations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return registrationRepository.findByUserId(user.getId()).stream()
                .map(RegistrationResponse::fromRegistration)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistrationResponse> getEventRegistrations(Long eventId, String organizerEmail, Pageable pageable) {
        verifyEventOwnership(eventId, organizerEmail);
        return registrationRepository.findByEventId(eventId, pageable)
                .map(RegistrationResponse::fromRegistration);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RegistrationResponse> searchEventRegistrations(Long eventId, String keyword,
                                                                String organizerEmail, Pageable pageable) {
        verifyEventOwnership(eventId, organizerEmail);
        return registrationRepository.searchByEventAndKeyword(eventId, keyword, pageable)
                .map(RegistrationResponse::fromRegistration);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isUserRegistered(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return registrationRepository.existsByUserIdAndEventId(user.getId(), eventId);
    }

    private void verifyEventOwnership(Long eventId, String organizerEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        User user = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isOrganizer = event.getOrganizer().getEmail().equals(organizerEmail);
        boolean isAdmin = user.getRole() == User.Role.ADMIN;

        if (!isOrganizer && !isAdmin) {
            throw new SecurityException("You are not authorized to view registrations for this event");
        }
    }
}
