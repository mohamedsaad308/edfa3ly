package com.edfaaly.app.model;

import java.util.List;

public class Models {

    public static class RegisterRequest {
        public String fullName;
        public String phoneNumber;
        public String password;
        public String userType; // "RIDER" أو "DRIVER"
        public String cardToken;
        public String licensePlate;
    }

    public static class LoginRequest {
        public String phoneNumber;
        public String password;

        public LoginRequest(String phoneNumber, String password) {
            this.phoneNumber = phoneNumber;
            this.password = password;
        }
    }

    public static class AuthResponse {
        public String token;
        public Long userId;
        public String userType;
        public String driverShortCode;
    }

    public static class ResolveDriverRequest {
        public String qrValue;
        public String manualCode;
    }

    public static class DriverSummaryResponse {
        public Long driverId;
        public String fullName;
        public String driverShortCode;
        public Double ratingAvg;
        public Long activeTripId;
    }

    public static class PaymentRequest {
        public Long driverId;
        public Double amount;
        public String paymentMethod; // "WALLET" أو "MOBILE_WALLET" (المرحلة الحالية) - INSTAPAY لاحقًا
        public String inputType;     // "QR_SCAN" أو "MANUAL_ID"
        public String clientRequestId; // UUID يتولد مرة واحدة في الشاشة - يمنع تكرار العملية لو الشبكة قطعت وأعاد المحاولة
        public String seatNumber; // اختياري (Option not default) - ممكن يفضل null عادي، ومفيش مشكلة لو نفس الكرسي دفع أكتر من مرة
    }

    public static class TransactionResponse {
        public Long transactionId;
        public String counterpartyName;
        public Double amount;
        public String status;
        public String paymentMethod;
        public String dateTime;
        public Long tripId;
        public String seatNumber;
    }

    public static class StartTripRequest {
        public String fromLocation;
        public String toLocation;
    }

    public static class TripSummaryResponse {
        public Long tripId;
        public String status;
        public String fromLocation;
        public String toLocation;
        public Double totalCollected;
        public Integer ridersCount;
        public String startedAt;
        public String endedAt;
    }

    public static class FeedbackRequest {
        public Long transactionId;
        public Integer rating;
        public String comment;
    }

    public static class NotificationResponse {
        public Long id;
        public String title;
        public String body;
        public Boolean isRead;
        public String createdAt;
    }

    public static class BalanceResponse {
        public Double balance;
    }

    public static class QrCodeResponse {
        public String qrValue;
        public String driverShortCode;
    }

    public static class DriverProfileResponse {
        public String fullName;
        public String driverShortCode;
        public Double ratingAvg;
        public Integer ratingCount;
    }

    public static class FeedbackResponse {
        public String riderName;
        public Integer rating;
        public String comment;
        public String createdAt;
    }
}
