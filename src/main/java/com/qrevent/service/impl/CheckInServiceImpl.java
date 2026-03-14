package com.qrevent.service.impl;

import com.qrevent.dto.CheckInRequest;
import com.qrevent.dto.ResponseDTOs.CheckInResponse;
import com.qrevent.dto.ResponseDTOs.RegistrationResponse;
import com.qrevent.exception.ResourceNotFoundException;
import com.qrevent.model.Event;
import com.qrevent.model.Registration;
import com.qrevent.model.User;
import com.qrevent.repository.EventRepository;
import com.qrevent.repository.RegistrationRepository;
import com.qrevent.repository.UserRepository;
import com.qrevent.service.CheckInService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CheckInServiceImpl implements CheckInService {

    private static final Logger log =
            LoggerFactory.getLogger(CheckInServiceImpl.class);

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    // Manual constructor
    public CheckInServiceImpl(RegistrationRepository registrationRepository,
                              EventRepository eventRepository,
                              UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public CheckInResponse processCheckIn(CheckInRequest request, String staffEmail) {

        Registration registration =
                registrationRepository.findByQrToken(request.getQrToken())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Invalid QR code"));

        return performCheckIn(registration, staffEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public CheckInResponse verifyQrToken(String qrToken) {

        Registration registration =
                registrationRepository.findByQrToken(qrToken).orElse(null);

        CheckInResponse response = new CheckInResponse();

        if (registration == null) {
            response.setSuccess(false);
            response.setMessage("Invalid QR code - registration not found");
            return response;
        }

        if (registration.getStatus() == Registration.RegistrationStatus.CANCELLED) {

            response.setSuccess(false);
            response.setMessage("Registration has been cancelled");
            response.setAttendeeName(registration.getUser().getFullName());
            response.setEventTitle(registration.getEvent().getTitle());

            return response;
        }

        if (registration.isCheckedIn()) {

            response.setSuccess(false);
            response.setMessage("Already checked in at " + registration.getCheckedInAt());
            response.setAttendeeName(registration.getUser().getFullName());
            response.setAttendeeEmail(registration.getUser().getEmail());
            response.setEventTitle(registration.getEvent().getTitle());
            response.setCheckedInAt(registration.getCheckedInAt());
            response.setRegistrationId(registration.getId());

            return response;
        }

        response.setSuccess(true);
        response.setMessage("Valid registration - ready to check in");
        response.setAttendeeName(registration.getUser().getFullName());
        response.setAttendeeEmail(registration.getUser().getEmail());
        response.setEventTitle(registration.getEvent().getTitle());
        response.setRegistrationId(registration.getId());

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponse> getCheckedInAttendees(Long eventId, String organizerEmail) {

        verifyEventOwnership(eventId, organizerEmail);

        return registrationRepository.findCheckedInByEventId(eventId)
                .stream()
                .map(RegistrationResponse::fromRegistration)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CheckInResponse manualCheckIn(Long registrationId, String staffEmail) {

        Registration registration =
                registrationRepository.findById(registrationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Registration not found with id: " + registrationId));

        return performCheckIn(registration, staffEmail);
    }

    @Override
    @Transactional
    public void undoCheckIn(Long registrationId, String organizerEmail) {

        Registration registration =
                registrationRepository.findById(registrationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Registration not found with id: " + registrationId));

        verifyEventOwnership(registration.getEvent().getId(), organizerEmail);

        if (!registration.isCheckedIn()) {
            throw new IllegalStateException("This registration has not checked in yet");
        }

        registration.setCheckedInAt(null);
        registration.setCheckedInBy(null);

        registrationRepository.save(registration);

        log.info("Check-in undone for registration {} by {}",
                registrationId,
                organizerEmail);
    }

    private CheckInResponse performCheckIn(Registration registration, String staffEmail) {

        CheckInResponse response = new CheckInResponse();

        if (registration.getStatus() == Registration.RegistrationStatus.CANCELLED) {

            response.setSuccess(false);
            response.setMessage("Registration has been cancelled");
            response.setAttendeeName(registration.getUser().getFullName());
            response.setEventTitle(registration.getEvent().getTitle());

            return response;
        }

        if (registration.isCheckedIn()) {

            response.setSuccess(false);
            response.setMessage("Already checked in at " + registration.getCheckedInAt());
            response.setAttendeeName(registration.getUser().getFullName());
            response.setAttendeeEmail(registration.getUser().getEmail());
            response.setEventTitle(registration.getEvent().getTitle());
            response.setCheckedInAt(registration.getCheckedInAt());
            response.setRegistrationId(registration.getId());

            return response;
        }

        if (registration.getEvent().getStatus() == Event.EventStatus.CANCELLED) {

            response.setSuccess(false);
            response.setMessage("This event has been cancelled");
            response.setAttendeeName(registration.getUser().getFullName());
            response.setEventTitle(registration.getEvent().getTitle());

            return response;
        }

        LocalDateTime now = LocalDateTime.now();

        registration.setCheckedInAt(now);
        registration.setCheckedInBy(staffEmail);

        registrationRepository.save(registration);

        log.info("Check-in successful: registration={}, attendee={}, event='{}', staff={}",
                registration.getId(),
                registration.getUser().getEmail(),
                registration.getEvent().getTitle(),
                staffEmail);

        response.setSuccess(true);
        response.setMessage("Check-in successful! Welcome, " +
                registration.getUser().getFirstName() + "!");
        response.setAttendeeName(registration.getUser().getFullName());
        response.setAttendeeEmail(registration.getUser().getEmail());
        response.setEventTitle(registration.getEvent().getTitle());
        response.setCheckedInAt(now);
        response.setRegistrationId(registration.getId());

        return response;
    }

    private void verifyEventOwnership(Long eventId, String organizerEmail) {

        Event event =
                eventRepository.findById(eventId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Event not found with id: " + eventId));

        User user =
                userRepository.findByEmail(organizerEmail)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("User not found"));

        boolean isOrganizer =
                event.getOrganizer().getEmail().equals(organizerEmail);

        boolean isAdmin =
                user.getRole() == User.Role.ADMIN;

        if (!isOrganizer && !isAdmin) {

            throw new SecurityException(
                    "You are not authorized to manage check-ins for this event");
        }
    }
}