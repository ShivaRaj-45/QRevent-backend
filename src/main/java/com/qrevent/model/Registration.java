package com.qrevent.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    private String qrToken;

    @Column(columnDefinition = "TEXT")
    private String qrCode;

    @Enumerated(EnumType.STRING)
    private RegistrationStatus status;

    private LocalDateTime checkedInAt;

    private String checkedInBy;

    private LocalDateTime registeredAt;

    public Registration() {}

    public Registration(Long id, User user, Event event, String qrToken, String qrCode, RegistrationStatus status, LocalDateTime checkedInAt, String checkedInBy, LocalDateTime registeredAt) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.qrToken = qrToken;
        this.qrCode = qrCode;
        this.status = status;
        this.checkedInAt = checkedInAt;
        this.checkedInBy = checkedInBy;
        this.registeredAt = registeredAt;
    }

    public static RegistrationBuilder builder() {
        return new RegistrationBuilder();
    }

    public static class RegistrationBuilder {
        private User user;
        private Event event;
        private String qrToken;
        private String qrCode;
        private RegistrationStatus status;
        private LocalDateTime registeredAt;

        public RegistrationBuilder user(User user) {
            this.user = user;
            return this;
        }

        public RegistrationBuilder event(Event event) {
            this.event = event;
            return this;
        }

        public RegistrationBuilder qrToken(String qrToken) {
            this.qrToken = qrToken;
            return this;
        }

        public RegistrationBuilder qrCode(String qrCode) {
            this.qrCode = qrCode;
            return this;
        }

        public RegistrationBuilder status(RegistrationStatus status) {
            this.status = status;
            return this;
        }

        public RegistrationBuilder registeredAt(LocalDateTime registeredAt) {
            this.registeredAt = registeredAt;
            return this;
        }

        public Registration build() {
            Registration registration = new Registration();
            registration.setUser(this.user);
            registration.setEvent(this.event);
            registration.setQrToken(this.qrToken);
            registration.setQrCode(this.qrCode);
            registration.setStatus(this.status);
            registration.setRegisteredAt(this.registeredAt);
            return registration;
        }
    }

    public enum RegistrationStatus {
        CONFIRMED,
        CANCELLED
    }

    public boolean isCheckedIn() {
        return checkedInAt != null;
    }

    // ---------- GETTERS AND SETTERS ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }

    public String getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(String checkedInBy) {
        this.checkedInBy = checkedInBy;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }
}