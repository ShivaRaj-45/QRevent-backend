package com.qrevent.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.qrevent.model.Event;
import com.qrevent.model.Registration;
import com.qrevent.model.User;

import java.time.LocalDateTime;

public class ResponseDTOs {

    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private UserResponse user;
        
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public UserResponse getUser() { return user; }
        public void setUser(UserResponse user) { this.user = user; }
    }

    public static class UserResponse {
        private Long id;
        private String email;
        private String firstName;
        private String lastName;
        private String role;

        public static UserResponse fromUser(User user) {
            UserResponse res = new UserResponse();
            res.setId(user.getId());
            res.setEmail(user.getEmail());
            res.setFirstName(user.getFirstName());
            res.setLastName(user.getLastName());
            res.setRole(user.getRole().name());
            return res;
        }
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    public static class EventResponse {
        private Long id;
        private String title;
        private String description;
        private String location;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime startTime;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime endTime;
        private Integer capacity;
        private boolean isPublic;
        private String imageUrl;
        private String status;

        public static EventResponse fromEvent(Event event) {
            EventResponse res = new EventResponse();
            res.setId(event.getId());
            res.setTitle(event.getTitle());
            res.setDescription(event.getDescription());
            res.setLocation(event.getLocation());
            res.setStartTime(event.getStartTime());
            res.setEndTime(event.getEndTime());
            res.setCapacity(event.getCapacity());
            res.setPublic(event.isPublic());
            res.setImageUrl(event.getImageUrl());
            res.setStatus(event.getStatus() != null ? event.getStatus().name() : null);
            return res;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public Integer getCapacity() { return capacity; }
        public void setCapacity(Integer capacity) { this.capacity = capacity; }
        public boolean isPublic() { return isPublic; }
        public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class EventStatsResponse {
        private Long eventId;
        private String eventTitle;
        private Integer totalCapacity;
        private long totalRegistrations;
        private long totalCheckedIn;
        private long pendingCheckIn;
        private double checkInRate;

        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
        public Integer getTotalCapacity() { return totalCapacity; }
        public void setTotalCapacity(Integer totalCapacity) { this.totalCapacity = totalCapacity; }
        public long getTotalRegistrations() { return totalRegistrations; }
        public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
        public long getTotalCheckedIn() { return totalCheckedIn; }
        public void setTotalCheckedIn(long totalCheckedIn) { this.totalCheckedIn = totalCheckedIn; }
        public long getPendingCheckIn() { return pendingCheckIn; }
        public void setPendingCheckIn(long pendingCheckIn) { this.pendingCheckIn = pendingCheckIn; }
        public double getCheckInRate() { return checkInRate; }
        public void setCheckInRate(double checkInRate) { this.checkInRate = checkInRate; }
    }

    public static class CheckInResponse {
        private boolean success;
        private String message;
        private String attendeeName;
        private String attendeeEmail;
        private String eventTitle;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime checkedInAt;
        private Long registrationId;

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getAttendeeName() { return attendeeName; }
        public void setAttendeeName(String attendeeName) { this.attendeeName = attendeeName; }
        public String getAttendeeEmail() { return attendeeEmail; }
        public void setAttendeeEmail(String attendeeEmail) { this.attendeeEmail = attendeeEmail; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
        public LocalDateTime getCheckedInAt() { return checkedInAt; }
        public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
        public Long getRegistrationId() { return registrationId; }
        public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
    }

    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public ApiResponse() {}

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ApiResponse<T> success(String message, T data) {
            return new ApiResponse<>(true, message, data);
        }

        public static <T> ApiResponse<T> success(String message) {
            return new ApiResponse<>(true, message, null);
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }

    public static class RegistrationResponse {
        private Long id;
        private String qrToken;
        private String qrCode;
        private boolean checkedIn;
        private String status;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime registeredAt;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime checkedInAt;
        private UserResponse attendee;
        private Long eventId;
        private String eventTitle;

        public static RegistrationResponse fromRegistration(Registration registration) {
            RegistrationResponse res = new RegistrationResponse();
            res.setId(registration.getId());
            res.setQrToken(registration.getQrToken());
            res.setQrCode(registration.getQrCode());
            res.setCheckedIn(registration.isCheckedIn());
            res.setStatus(registration.getStatus() != null ? registration.getStatus().name() : null);
            res.setRegisteredAt(registration.getRegisteredAt());
            res.setCheckedInAt(registration.getCheckedInAt());
            if (registration.getUser() != null) {
                res.setAttendee(UserResponse.fromUser(registration.getUser()));
            }
            if (registration.getEvent() != null) {
                res.setEventId(registration.getEvent().getId());
                res.setEventTitle(registration.getEvent().getTitle());
            }
            return res;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getQrToken() { return qrToken; }
        public void setQrToken(String qrToken) { this.qrToken = qrToken; }
        public String getQrCode() { return qrCode; }
        public void setQrCode(String qrCode) { this.qrCode = qrCode; }
        public boolean isCheckedIn() { return checkedIn; }
        public void setCheckedIn(boolean checkedIn) { this.checkedIn = checkedIn; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDateTime getRegisteredAt() { return registeredAt; }
        public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
        public LocalDateTime getCheckedInAt() { return checkedInAt; }
        public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
        public UserResponse getAttendee() { return attendee; }
        public void setAttendee(UserResponse attendee) { this.attendee = attendee; }
        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
    }
}