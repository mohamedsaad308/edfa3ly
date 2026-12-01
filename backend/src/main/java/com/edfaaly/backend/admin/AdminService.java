package com.edfaaly.backend.admin;

import com.edfaaly.backend.model.Feedback;
import com.edfaaly.backend.model.Transaction;
import com.edfaaly.backend.model.Trip;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.enums.TransactionStatus;
import com.edfaaly.backend.model.enums.TripStatus;
import com.edfaaly.backend.model.enums.UserType;
import com.edfaaly.backend.repository.FeedbackRepository;
import com.edfaaly.backend.repository.TransactionRepository;
import com.edfaaly.backend.repository.TripRepository;
import com.edfaaly.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * منطق لوحة تحكم الإدارة: إحصائيات وجداول Read-only مجمّعة من نفس الجداول
 * اللي بيستخدمها التطبيق، من غير أي تأثير على بيانات الموبايل.
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final TransactionRepository transactionRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminDtos.AdminStatsResponse getStats() {
        List<User> users = userRepository.findAll();
        List<Trip> trips = tripRepository.findAll();
        List<Transaction> transactions = transactionRepository.findAll();
        List<Feedback> feedback = feedbackRepository.findAll();

        long riders = users.stream().filter(u -> u.getUserType() == UserType.RIDER).count();
        long drivers = users.stream().filter(u -> u.getUserType() == UserType.DRIVER).count();
        long activeTrips = trips.stream().filter(t -> t.getStatus() == TripStatus.ACTIVE).count();
        long successful = transactions.stream().filter(t -> t.getStatus() == TransactionStatus.SUCCESS).count();
        long failed = transactions.stream().filter(t -> t.getStatus() == TransactionStatus.FAILED).count();
        double revenue = transactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
                .mapToDouble(t -> t.getAmount() == null ? 0.0 : t.getAmount())
                .sum();
        double avgRating = feedback.stream().mapToInt(Feedback::getRating).average().orElse(0.0);

        return new AdminDtos.AdminStatsResponse(
                riders, drivers, trips.size(), activeTrips,
                transactions.size(), successful, failed, revenue, avgRating);
    }

    public AdminDtos.AdminTablesResponse getTables() {
        List<User> users = userRepository.findAll();
        List<Trip> trips = tripRepository.findAll(Sort.by(Sort.Direction.DESC, "startedAt"));
        List<Transaction> transactions = transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Feedback> feedback = feedbackRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        List<AdminDtos.DriverRow> driverRows = users.stream()
                .filter(u -> u.getUserType() == UserType.DRIVER)
                .map(u -> {
                    List<Trip> driverTrips = trips.stream()
                            .filter(t -> t.getDriver().getId().equals(u.getId()))
                            .toList();
                    double collected = driverTrips.stream()
                            .mapToDouble(t -> t.getTotalCollected() == null ? 0.0 : t.getTotalCollected())
                            .sum();
                    return new AdminDtos.DriverRow(
                            u.getId(), u.getFullName(), u.getPhoneNumber(), u.getLicensePlate(),
                            u.getRatingAvg(), u.getRatingCount(), driverTrips.size(), collected);
                })
                .sorted(Comparator.comparing(AdminDtos.DriverRow::id))
                .toList();

        List<AdminDtos.TripRow> tripRows = trips.stream()
                .map(t -> new AdminDtos.TripRow(
                        t.getId(), t.getDriver().getFullName(), t.getDriver().getLicensePlate(),
                        t.getFromLocation(), t.getToLocation(), t.getStatus().name(),
                        t.getTotalCollected(), t.getRidersCount(), t.getStartedAt(), t.getEndedAt()))
                .toList();

        List<AdminDtos.TransactionRow> txnRows = transactions.stream()
                .map(t -> new AdminDtos.TransactionRow(
                        t.getId(), t.getRider().getFullName(), t.getDriver().getFullName(),
                        t.getAmount(), t.getPaymentMethod().name(), t.getInputType().name(),
                        t.getStatus().name(), t.getSeatNumber(), t.getCreatedAt()))
                .toList();

        List<AdminDtos.FeedbackRow> feedbackRows = feedback.stream()
                .map(f -> new AdminDtos.FeedbackRow(
                        f.getId(), f.getRider().getFullName(), f.getDriver().getFullName(),
                        f.getRating(), f.getComment(), f.getCreatedAt()))
                .toList();

        return new AdminDtos.AdminTablesResponse(driverRows, tripRows, txnRows, feedbackRows);
    }
}
