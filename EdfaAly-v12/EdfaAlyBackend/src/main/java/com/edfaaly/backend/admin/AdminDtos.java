package com.edfaaly.backend.admin;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTOs للوحة تحكم الإدارة (Web Dashboard) - كلها Read-only بتتعرض في صفحة الويب.
 */
public class AdminDtos {

    public record AdminStatsResponse(
            long totalRiders,
            long totalDrivers,
            long totalTrips,
            long activeTrips,
            long totalTransactions,
            long successfulTransactions,
            long failedTransactions,
            double totalRevenue,
            double averageRating
    ) {}

    public record DriverRow(
            Long id,
            String fullName,
            String phoneNumber,
            String licensePlate,
            Double ratingAvg,
            Integer ratingCount,
            long tripsCount,
            double totalCollected
    ) {}

    public record TripRow(
            Long id,
            String driverName,
            String licensePlate,
            String fromLocation,
            String toLocation,
            String status,
            Double totalCollected,
            Integer ridersCount,
            LocalDateTime startedAt,
            LocalDateTime endedAt
    ) {}

    public record TransactionRow(
            Long id,
            String riderName,
            String driverName,
            Double amount,
            String paymentMethod,
            String inputType,
            String status,
            String seatNumber,
            LocalDateTime createdAt
    ) {}

    public record FeedbackRow(
            Long id,
            String riderName,
            String driverName,
            Integer rating,
            String comment,
            LocalDateTime createdAt
    ) {}

    public record AdminTablesResponse(
            List<DriverRow> drivers,
            List<TripRow> trips,
            List<TransactionRow> transactions,
            List<FeedbackRow> feedback
    ) {}
}
