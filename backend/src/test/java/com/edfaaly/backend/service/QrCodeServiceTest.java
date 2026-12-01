package com.edfaaly.backend.service;

import com.edfaaly.backend.model.QrCode;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.repository.QrCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QrCodeServiceTest {

    @Mock private QrCodeRepository qrCodeRepository;

    @InjectMocks private QrCodeService qrCodeService;

    private User driver;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");
    }

    @Test
    void getOrCreateActiveCode_existingActive_returnsItWithoutCreating() {
        QrCode existing = new QrCode();
        existing.setQrValue("existing-value");
        existing.setIsActive(true);

        when(qrCodeRepository.findByDriverAndIsActiveTrue(driver)).thenReturn(Optional.of(existing));

        QrCode result = qrCodeService.getOrCreateActiveCode(driver);

        assertSame(existing, result);
        verify(qrCodeRepository, never()).save(any());
    }

    @Test
    void getOrCreateActiveCode_none_createsNewActiveUuidCode() {
        when(qrCodeRepository.findByDriverAndIsActiveTrue(driver)).thenReturn(Optional.empty());
        when(qrCodeRepository.save(any(QrCode.class))).thenAnswer(inv -> inv.getArgument(0));

        QrCode result = qrCodeService.getOrCreateActiveCode(driver);

        assertTrue(result.getIsActive());
        assertSame(driver, result.getDriver());
        assertDoesNotThrow(() -> UUID.fromString(result.getQrValue()));
        verify(qrCodeRepository).save(result);
    }

    @Test
    void regenerate_deactivatesOldCodeAndCreatesNewOne() {
        QrCode old = new QrCode();
        old.setQrValue("old-value");
        old.setIsActive(true);

        when(qrCodeRepository.findByDriverAndIsActiveTrue(driver)).thenReturn(Optional.of(old));
        when(qrCodeRepository.save(any(QrCode.class))).thenAnswer(inv -> inv.getArgument(0));

        QrCode result = qrCodeService.regenerate(driver);

        assertFalse(old.getIsActive());
        assertNotEquals("old-value", result.getQrValue());
        assertTrue(result.getIsActive());
        verify(qrCodeRepository, times(2)).save(any(QrCode.class));
    }

    @Test
    void regenerate_noExistingCode_createsNewOne() {
        when(qrCodeRepository.findByDriverAndIsActiveTrue(driver)).thenReturn(Optional.empty());
        when(qrCodeRepository.save(any(QrCode.class))).thenAnswer(inv -> inv.getArgument(0));

        QrCode result = qrCodeService.regenerate(driver);

        assertTrue(result.getIsActive());
        verify(qrCodeRepository, times(1)).save(any(QrCode.class));
    }

    @Test
    void resolveDriverByQr_validActiveCode_returnsDriver() {
        QrCode qr = new QrCode();
        qr.setDriver(driver);
        qr.setIsActive(true);

        when(qrCodeRepository.findByQrValueAndIsActiveTrue("qr-123")).thenReturn(Optional.of(qr));

        User result = qrCodeService.resolveDriverByQr("qr-123");

        assertSame(driver, result);
    }

    @Test
    void resolveDriverByQr_invalidCode_throws() {
        when(qrCodeRepository.findByQrValueAndIsActiveTrue("bad")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> qrCodeService.resolveDriverByQr("bad"));
    }
}
