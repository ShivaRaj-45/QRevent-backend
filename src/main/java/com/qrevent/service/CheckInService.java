package com.qrevent.service;

import com.qrevent.dto.CheckInRequest;
import com.qrevent.dto.ResponseDTOs.CheckInResponse;
import com.qrevent.dto.ResponseDTOs.RegistrationResponse;

import java.util.List;

public interface CheckInService {

    CheckInResponse processCheckIn(CheckInRequest request, String staffEmail);

    CheckInResponse verifyQrToken(String qrToken);

    List<RegistrationResponse> getCheckedInAttendees(Long eventId, String organizerEmail);

    CheckInResponse manualCheckIn(Long registrationId, String staffEmail);

    void undoCheckIn(Long registrationId, String organizerEmail);
}
