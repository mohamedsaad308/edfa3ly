package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.StartTripRequest;
import com.edfaaly.backend.dto.TripSummaryResponse;
import com.edfaaly.backend.model.Trip;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.enums.TripStatus;
import com.edfaaly.backend.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock private TripRepository tripRepository;

    @InjectMocks private TripService tripService;

    private User driver;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");
    }

    private Trip closedTrip(LocalDateTime endedAt) {
        Trip trip = new Trip();
        trip.setId(50L);
        trip.setDriver(driver);
        trip.setStatus(TripStatus.CLOSED);
        trip.setEndedAt(endedAt);
        return trip;
    }

    @Test
    void startTrip_noActiveTrip_createsNewActiveTrip() {
        StartTripRequest request = new StartTripRequest();
        request.setFromLocation("Ramses");
        request.setToLocation("Salam");

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0);
            if (t.getId() == null) t.setId(100L);
            return t;
        });

        TripSummaryResponse summary = tripService.startTrip(driver, request);

        assertEquals(100L, summary.getTripId());
        assertEquals("ACTIVE", summary.getStatus());
        assertEquals("Ramses", summary.getFromLocation());
        assertEquals("Salam", summary.getToLocation());
        assertEquals(0.0, summary.getTotalCollected());
        assertEquals(0, summary.getRidersCount());
        assertNotNull(summary.getStartedAt());
        assertNull(summary.getEndedAt());
    }

    @Test
    void startTrip_existingActiveTrip_closesItBeforeStartingNewOne() {
        Trip oldTrip = new Trip();
        oldTrip.setId(40L);
        oldTrip.setDriver(driver);
        oldTrip.setStatus(TripStatus.ACTIVE);

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.of(oldTrip));
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0);
            if (t.getId() == null) t.setId(101L);
            return t;
        });

        TripSummaryResponse summary = tripService.startTrip(driver, new StartTripRequest());

        assertEquals(TripStatus.CLOSED, oldTrip.getStatus());
        assertNotNull(oldTrip.getEndedAt());
        assertEquals(101L, summary.getTripId());
        verify(tripRepository, times(2)).save(any(Trip.class));
    }

    @Test
    void getActiveTrip_exists_returnsSummary() {
        Trip trip = new Trip();
        trip.setId(60L);
        trip.setDriver(driver);
        trip.setStatus(TripStatus.ACTIVE);

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.of(trip));

        TripSummaryResponse summary = tripService.getActiveTrip(driver);

        assertEquals(60L, summary.getTripId());
        assertEquals("ACTIVE", summary.getStatus());
    }

    @Test
    void getActiveTrip_none_throws() {
        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> tripService.getActiveTrip(driver));
    }

    @Test
    void endTrip_activeExists_closesIt() {
        Trip trip = new Trip();
        trip.setId(70L);
        trip.setDriver(driver);
        trip.setStatus(TripStatus.ACTIVE);

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.of(trip));

        TripSummaryResponse summary = tripService.endTrip(driver);

        assertEquals("CLOSED", summary.getStatus());
        assertNotNull(summary.getEndedAt());
        verify(tripRepository).save(trip);
    }

    @Test
    void endTrip_noActiveTrip_throws() {
        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> tripService.endTrip(driver));
        verify(tripRepository, never()).save(any());
    }

    @Test
    void addToTrip_accumulatesTotalAndRidersCount() {
        Trip trip = new Trip();
        trip.setTotalCollected(10.0);
        trip.setRidersCount(1);

        tripService.addToTrip(trip, 5.0);

        assertEquals(15.0, trip.getTotalCollected());
        assertEquals(2, trip.getRidersCount());
        verify(tripRepository).save(trip);
    }

    @Test
    void getTripForNewPayment_activeTripExists_returnsItNotLate() {
        Trip active = new Trip();
        active.setStatus(TripStatus.ACTIVE);
        boolean[] isLate = new boolean[1];

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.of(active));

        Trip result = tripService.getTripForNewPayment(driver, isLate);

        assertSame(active, result);
        assertFalse(isLate[0]);
    }

    @Test
    void getTripForNewPayment_recentlyClosedTrip_returnsItAsLateAddition() {
        Trip recent = closedTrip(LocalDateTime.now().minusMinutes(5));
        boolean[] isLate = new boolean[1];

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());
        when(tripRepository.findByDriverOrderByStartedAtDesc(driver)).thenReturn(List.of(recent));

        Trip result = tripService.getTripForNewPayment(driver, isLate);

        assertSame(recent, result);
        assertTrue(isLate[0]);
    }

    @Test
    void getTripForNewPayment_oldClosedTrip_outsideGraceWindow_returnsNull() {
        Trip old = closedTrip(LocalDateTime.now().minusMinutes(30));
        boolean[] isLate = new boolean[1];

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());
        when(tripRepository.findByDriverOrderByStartedAtDesc(driver)).thenReturn(List.of(old));

        Trip result = tripService.getTripForNewPayment(driver, isLate);

        assertNull(result);
        assertFalse(isLate[0]);
    }

    @Test
    void getTripForNewPayment_noTripsAtAll_returnsNull() {
        boolean[] isLate = new boolean[1];

        when(tripRepository.findByDriverAndStatus(driver, TripStatus.ACTIVE)).thenReturn(Optional.empty());
        when(tripRepository.findByDriverOrderByStartedAtDesc(driver)).thenReturn(List.of());

        Trip result = tripService.getTripForNewPayment(driver, isLate);

        assertNull(result);
        assertFalse(isLate[0]);
    }
}
