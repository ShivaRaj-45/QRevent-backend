package com.qrevent.dto;

import jakarta.validation.constraints.NotBlank;
public class CheckInRequest {

    @NotBlank(message = "QR token is required")
    private String qrToken;

    private String staffId; // Optional: ID of staff processing check-in

    public CheckInRequest() {}

    public CheckInRequest(String qrToken, String staffId) {
        this.qrToken = qrToken;
        this.staffId = staffId;
    }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
}
