package com.qrevent.service;

import com.qrevent.dto.ResponseDTOs.RegistrationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RegistrationService {

    RegistrationResponse registerForEvent(Long eventId, String userEmail);

    void cancelRegistration(Long registrationId, String userEmail);

    RegistrationResponse getRegistrationById(Long registrationId, String userEmail);

    List<RegistrationResponse> getUserRegistrations(String userEmail);

    Page<RegistrationResponse> getEventRegistrations(Long eventId, String organizerEmail, Pageable pageable);

    Page<RegistrationResponse> searchEventRegistrations(Long eventId, String keyword,
                                                        String organizerEmail, Pageable pageable);

    boolean isUserRegistered(Long eventId, String userEmail);
}
