package com.edfaaly.app.network;

import com.edfaaly.app.model.Models.*;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    // ===== المصادقة =====
    @POST("api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    // ===== السائق - كود QR =====
    @GET("api/driver/qrcode")
    Call<QrCodeResponse> getQrCode();

    @POST("api/driver/qrcode/regenerate")
    Call<QrCodeResponse> regenerateQrCode();

    // ===== بروفايل السائق =====
    @GET("api/driver/profile")
    Call<DriverProfileResponse> getDriverProfile();

    // ===== تقييمات السائق =====
    @GET("api/feedback/driver")
    Call<List<FeedbackResponse>> getDriverRatings();

    // ===== المشاوير =====
    @POST("api/trips/start")
    Call<TripSummaryResponse> startTrip(@Body StartTripRequest request);

    @GET("api/trips/active")
    Call<TripSummaryResponse> getActiveTrip();

    @POST("api/trips/end")
    Call<TripSummaryResponse> endTrip();

    // ===== الدفع =====
    @POST("api/payment/resolve-driver")
    Call<DriverSummaryResponse> resolveDriver(@Body ResolveDriverRequest request);

    @POST("api/payment/pay")
    Call<TransactionResponse> pay(@Body PaymentRequest request);

    // ===== المحفظة =====
    @GET("api/wallet/balance")
    Call<BalanceResponse> getBalance();

    // ===== السجل =====
    @GET("api/history/rider")
    Call<List<TransactionResponse>> getRiderHistory();

    @GET("api/history/driver")
    Call<List<TransactionResponse>> getDriverHistory();

    // ===== التقييم =====
    @POST("api/feedback")
    Call<Void> submitFeedback(@Body FeedbackRequest request);

    // ===== الإشعارات =====
    @GET("api/notifications")
    Call<List<NotificationResponse>> getNotifications();
}
