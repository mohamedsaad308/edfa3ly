package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.PaymentRequest;
import com.edfaaly.backend.dto.TransactionResponse;
import com.edfaaly.backend.model.Transaction;
import com.edfaaly.backend.model.Trip;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.enums.PaymentInputType;
import com.edfaaly.backend.model.enums.PaymentMethod;
import com.edfaaly.backend.model.enums.TransactionStatus;
import com.edfaaly.backend.repository.TransactionRepository;
import com.edfaaly.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @Mock private WalletService walletService;
    @Mock private TripService tripService;
    @Mock private NotificationService notificationService;

    @InjectMocks private PaymentService paymentService;

    private User rider;
    private User driver;
    private PaymentRequest request;

    @BeforeEach
    void setUp() {
        rider = new User();
        rider.setId(1L);
        rider.setFullName("Sara Rider");

        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");

        request = new PaymentRequest();
        request.setDriverId(2L);
        request.setAmount(25.0);
        request.setPaymentMethod(PaymentMethod.WALLET);
        request.setInputType(PaymentInputType.QR_SCAN);
        request.setClientRequestId("req-001");
    }

    private void stubSuccessfulSave() {
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });
    }

    @Test
    void pay_wallet_success_debitsRiderCreditsDriverAndLinksActiveTrip() {
        Trip activeTrip = new Trip();
        activeTrip.setId(5L);

        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(tripService.getTripForNewPayment(eq(driver), any(boolean[].class))).thenAnswer(inv -> {
            boolean[] isLate = inv.getArgument(1);
            isLate[0] = false;
            return activeTrip;
        });
        stubSuccessfulSave();

        TransactionResponse response = paymentService.pay(rider, request);

        assertEquals(10L, response.getTransactionId());
        assertEquals("Driver Ahmed", response.getCounterpartyName());
        assertEquals(25.0, response.getAmount());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("WALLET", response.getPaymentMethod());
        assertEquals(5L, response.getTripId());

        verify(walletService).debit(rider, 25.0);
        verify(walletService).credit(driver, 25.0);
        verify(tripService).addToTrip(activeTrip, 25.0);
        verify(notificationService).send(eq(rider), anyString(), anyString());
        verify(notificationService).send(eq(driver), anyString(), anyString());

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());
        Transaction saved = txCaptor.getValue();
        assertEquals(TransactionStatus.SUCCESS, saved.getStatus());
        assertEquals("req-001", saved.getClientRequestId());
        assertFalse(saved.getLateAddition());
        assertSame(activeTrip, saved.getTrip());
    }

    @Test
    void pay_duplicateClientRequestId_returnsExistingWithoutChargingAgain() {
        Transaction existing = new Transaction();
        existing.setId(99L);
        existing.setRider(rider);
        existing.setDriver(driver);
        existing.setAmount(25.0);
        existing.setStatus(TransactionStatus.SUCCESS);
        existing.setPaymentMethod(PaymentMethod.WALLET);
        existing.setClientRequestId("req-001");

        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.of(existing));

        TransactionResponse response = paymentService.pay(rider, request);

        assertEquals(99L, response.getTransactionId());
        verifyNoInteractions(walletService);
        verifyNoInteractions(tripService);
        verifyNoInteractions(notificationService);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void pay_driverNotFound_throws() {
        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> paymentService.pay(rider, request));
        verifyNoInteractions(walletService);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void pay_walletDebitFails_transactionMarkedFailedAndExceptionPropagates() {
        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(tripService.getTripForNewPayment(eq(driver), any(boolean[].class))).thenReturn(null);
        doThrow(new IllegalStateException("insufficient")).when(walletService).debit(rider, 25.0);

        assertThrows(IllegalStateException.class, () -> paymentService.pay(rider, request));

        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());
        assertEquals(TransactionStatus.FAILED, txCaptor.getValue().getStatus());

        verify(walletService, never()).credit(any(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void pay_noTripAvailable_succeedsWithoutTripLink() {
        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(tripService.getTripForNewPayment(eq(driver), any(boolean[].class))).thenAnswer(inv -> {
            boolean[] isLate = inv.getArgument(1);
            isLate[0] = false;
            return null;
        });
        stubSuccessfulSave();

        TransactionResponse response = paymentService.pay(rider, request);

        assertNull(response.getTripId());
        assertEquals("SUCCESS", response.getStatus());
        verify(tripService, never()).addToTrip(any(), anyDouble());
        verify(walletService).credit(driver, 25.0);
    }

    @Test
    void pay_latePaymentWithinGraceWindow_markedAsLateAddition() {
        Trip closedTrip = new Trip();
        closedTrip.setId(8L);

        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(tripService.getTripForNewPayment(eq(driver), any(boolean[].class))).thenAnswer(inv -> {
            boolean[] isLate = inv.getArgument(1);
            isLate[0] = true;
            return closedTrip;
        });
        stubSuccessfulSave();

        TransactionResponse response = paymentService.pay(rider, request);

        assertEquals(8L, response.getTripId());
        ArgumentCaptor<Transaction> txCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCaptor.capture());
        assertTrue(txCaptor.getValue().getLateAddition());
        verify(tripService).addToTrip(closedTrip, 25.0);
    }

    @Test
    void pay_externalWallet_skipsInternalDebitButCreditsDriver() {
        request.setPaymentMethod(PaymentMethod.EXTERNAL_WALLET);

        when(transactionRepository.findByClientRequestId("req-001")).thenReturn(Optional.empty());
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(tripService.getTripForNewPayment(eq(driver), any(boolean[].class))).thenReturn(null);
        stubSuccessfulSave();

        TransactionResponse response = paymentService.pay(rider, request);

        assertEquals("SUCCESS", response.getStatus());
        verify(walletService, never()).debit(any(), anyDouble());
        verify(walletService).credit(driver, 25.0);
    }
}
