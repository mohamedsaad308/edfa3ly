package com.edfaaly.backend.service;

import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.Wallet;
import com.edfaaly.backend.repository.WalletRepository;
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
class WalletServiceTest {

    @Mock private WalletRepository walletRepository;

    @InjectMocks private WalletService walletService;

    private User user;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        wallet = new Wallet();
        wallet.setId(11L);
        wallet.setUser(user);
        wallet.setBalance(100.0);
    }

    @Test
    void getWallet_exists_returnsIt() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.of(wallet));

        Wallet result = walletService.getWallet(user);

        assertSame(wallet, result);
    }

    @Test
    void getWallet_missing_throws() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> walletService.getWallet(user));
    }

    @Test
    void credit_increasesBalanceAndSaves() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.of(wallet));

        walletService.credit(user, 50.0);

        assertEquals(150.0, wallet.getBalance());
        assertNotNull(wallet.getUpdatedAt());
        verify(walletRepository).save(wallet);
    }

    @Test
    void debit_sufficientBalance_decreasesAndSaves() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.of(wallet));

        walletService.debit(user, 40.0);

        assertEquals(60.0, wallet.getBalance());
        verify(walletRepository).save(wallet);
    }

    @Test
    void debit_exactBalance_succeedsLeavingZero() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.of(wallet));

        walletService.debit(user, 100.0);

        assertEquals(0.0, wallet.getBalance());
        verify(walletRepository).save(wallet);
    }

    @Test
    void debit_insufficientBalance_throwsAndDoesNotSave() {
        when(walletRepository.findByUser(user)).thenReturn(Optional.of(wallet));

        assertThrows(IllegalStateException.class, () -> walletService.debit(user, 150.0));
        assertEquals(100.0, wallet.getBalance());
        verify(walletRepository, never()).save(any());
    }
}
