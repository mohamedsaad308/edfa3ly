package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.DriverSummaryResponse;
import com.edfaaly.backend.dto.ResolveDriverRequest;
import com.edfaaly.backend.model.Trip;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverResolutionServiceTest {

    @Mock private QrCodeService qrCodeService;
    @Mock private UserRepository userRepository;
    @Mock private TripService tripService;

    @InjectMocks private DriverResolutionService driverResolutionService;

    private User driver;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");
        driver.setDriverShortCode("ABC1234");
        driver.setRatingAvg(4.5);
    }

    @Test
    void resolve_byQrValue_returnsDriverWithActiveTripId() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setQrValue("qr-value-1");

        Trip activeTrip = new Trip();
        activeTrip.setId(7L);

        when(qrCodeService.resolveDriverByQr("qr-value-1")).thenReturn(driver);
        when(tripService.getActiveTripEntity(driver)).thenReturn(activeTrip);

        DriverSummaryResponse response = driverResolutionService.resolve(request);

        assertEquals(2L, response.getDriverId());
        assertEquals("Driver Ahmed", response.getFullName());
        assertEquals("ABC1234", response.getDriverShortCode());
        assertEquals(4.5, response.getRatingAvg());
        assertEquals(7L, response.getActiveTripId());
        verifyNoInteractions(userRepository);
    }

    @Test
    void resolve_byQrValue_noActiveTrip_activeTripIdIsNull() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setQrValue("qr-value-1");

        when(qrCodeService.resolveDriverByQr("qr-value-1")).thenReturn(driver);
        when(tripService.getActiveTripEntity(driver)).thenReturn(null);

        DriverSummaryResponse response = driverResolutionService.resolve(request);

        assertNull(response.getActiveTripId());
    }

    @Test
    void resolve_byManualCode_matchesShortCode() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setManualCode("ABC1234");

        when(userRepository.findByDriverShortCode("ABC1234")).thenReturn(Optional.of(driver));
        when(tripService.getActiveTripEntity(driver)).thenReturn(null);

        DriverSummaryResponse response = driverResolutionService.resolve(request);

        assertEquals(2L, response.getDriverId());
        verifyNoInteractions(qrCodeService);
    }

    @Test
    void resolve_byManualCode_fallsBackToLicensePlate() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setManualCode("XYZ999");

        when(userRepository.findByDriverShortCode("XYZ999")).thenReturn(Optional.empty());
        when(userRepository.findByLicensePlate("XYZ999")).thenReturn(Optional.of(driver));
        when(tripService.getActiveTripEntity(driver)).thenReturn(null);

        DriverSummaryResponse response = driverResolutionService.resolve(request);

        assertEquals(2L, response.getDriverId());
    }

    @Test
    void resolve_byManualCode_trimsAndUppercasesInput() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setManualCode("  abc1234  ");

        when(userRepository.findByDriverShortCode("ABC1234")).thenReturn(Optional.of(driver));
        when(tripService.getActiveTripEntity(driver)).thenReturn(null);

        DriverSummaryResponse response = driverResolutionService.resolve(request);

        assertEquals(2L, response.getDriverId());
        verify(userRepository).findByDriverShortCode("ABC1234");
    }

    @Test
    void resolve_manualCodeNotFound_throws() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setManualCode("UNKNOWN");

        when(userRepository.findByDriverShortCode("UNKNOWN")).thenReturn(Optional.empty());
        when(userRepository.findByLicensePlate("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> driverResolutionService.resolve(request));
    }

    @Test
    void resolve_neitherQrNorManualCode_throws() {
        ResolveDriverRequest request = new ResolveDriverRequest();

        assertThrows(IllegalArgumentException.class, () -> driverResolutionService.resolve(request));
        verifyNoInteractions(qrCodeService, userRepository, tripService);
    }

    @Test
    void resolve_blankQrAndBlankManualCode_throws() {
        ResolveDriverRequest request = new ResolveDriverRequest();
        request.setQrValue("   ");
        request.setManualCode("");

        assertThrows(IllegalArgumentException.class, () -> driverResolutionService.resolve(request));
    }
}
