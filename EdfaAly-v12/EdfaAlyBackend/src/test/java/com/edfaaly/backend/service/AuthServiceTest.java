package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.AuthResponse;
import com.edfaaly.backend.dto.LoginRequest;
import com.edfaaly.backend.dto.RegisterRequest;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.Wallet;
import com.edfaaly.backend.model.enums.UserType;
import com.edfaaly.backend.repository.UserRepository;
import com.edfaaly.backend.repository.WalletRepository;
import com.edfaaly.backend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private WalletRepository walletRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks private AuthService authService;

    private RegisterRequest riderRequest;

    @BeforeEach
    void setUp() {
        riderRequest = new RegisterRequest();
        riderRequest.setFullName("Sara Rider");
        riderRequest.setPhoneNumber("01000000001");
        riderRequest.setPassword("secret123");
        riderRequest.setUserType(UserType.RIDER);
    }

    @Test
    void register_rider_success_createsWalletAndReturnsToken() {
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtUtil.generateToken(1L, "RIDER")).thenReturn("jwt-token");

        AuthResponse response = authService.register(riderRequest);

        assertEquals("jwt-token", response.getToken());
        assertEquals(1L, response.getUserId());
        assertEquals("RIDER", response.getUserType());
        assertNull(response.getDriverShortCode());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("hashed-password", userCaptor.getValue().getPasswordHash());

        ArgumentCaptor<Wallet> walletCaptor = ArgumentCaptor.forClass(Wallet.class);
        verify(walletRepository).save(walletCaptor.capture());
        assertEquals(0.0, walletCaptor.getValue().getBalance());
        assertEquals(1L, walletCaptor.getValue().getUser().getId());
    }

    @Test
    void register_duplicatePhone_throws() {
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(riderRequest));
        verify(userRepository, never()).save(any());
        verify(walletRepository, never()).save(any());
    }

    @Test
    void register_driverWithoutLicensePlate_throws() {
        riderRequest.setUserType(UserType.DRIVER);
        riderRequest.setLicensePlate(null);
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");

        assertThrows(IllegalArgumentException.class, () -> authService.register(riderRequest));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_driverWithBlankLicensePlate_throws() {
        riderRequest.setUserType(UserType.DRIVER);
        riderRequest.setLicensePlate("   ");
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");

        assertThrows(IllegalArgumentException.class, () -> authService.register(riderRequest));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_driverWithExistingPlate_throws() {
        riderRequest.setUserType(UserType.DRIVER);
        riderRequest.setLicensePlate("ABC1234");
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.findByLicensePlate("ABC1234")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> authService.register(riderRequest));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_driver_success_plateNormalizedAndUsedAsShortCode() {
        riderRequest.setUserType(UserType.DRIVER);
        riderRequest.setLicensePlate(" abc 1234 ");
        when(userRepository.existsByPhoneNumber("01000000001")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.findByLicensePlate("ABC1234")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });
        when(jwtUtil.generateToken(7L, "DRIVER")).thenReturn("driver-token");

        AuthResponse response = authService.register(riderRequest);

        assertEquals("ABC1234", response.getDriverShortCode());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("ABC1234", userCaptor.getValue().getLicensePlate());
        assertEquals("ABC1234", userCaptor.getValue().getDriverShortCode());
    }

    @Test
    void login_success_returnsToken() {
        User user = new User();
        user.setId(3L);
        user.setUserType(UserType.RIDER);
        user.setPasswordHash("hashed");

        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("01000000001");
        request.setPassword("secret123");

        when(userRepository.findByPhoneNumber("01000000001")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken(3L, "RIDER")).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals(3L, response.getUserId());
    }

    @Test
    void login_unknownPhone_throws() {
        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("01999999999");
        request.setPassword("secret123");

        when(userRepository.findByPhoneNumber("01999999999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));
    }

    @Test
    void login_wrongPassword_throws() {
        User user = new User();
        user.setPasswordHash("hashed");

        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("01000000001");
        request.setPassword("wrong");

        when(userRepository.findByPhoneNumber("01000000001")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));
        verify(jwtUtil, never()).generateToken(any(), any());
    }
}
