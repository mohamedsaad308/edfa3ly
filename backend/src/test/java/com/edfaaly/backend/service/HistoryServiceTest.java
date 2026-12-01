package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.TransactionResponse;
import com.edfaaly.backend.model.Transaction;
import com.edfaaly.backend.model.Trip;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.model.enums.PaymentMethod;
import com.edfaaly.backend.model.enums.TransactionStatus;
import com.edfaaly.backend.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock private TransactionRepository transactionRepository;

    @InjectMocks private HistoryService historyService;

    private User rider;
    private User driver;
    private Transaction tx;

    @BeforeEach
    void setUp() {
        rider = new User();
        rider.setId(1L);
        rider.setFullName("Sara Rider");

        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");

        Trip trip = new Trip();
        trip.setId(5L);

        tx = new Transaction();
        tx.setId(10L);
        tx.setRider(rider);
        tx.setDriver(driver);
        tx.setTrip(trip);
        tx.setAmount(25.0);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setPaymentMethod(PaymentMethod.WALLET);
        tx.setSeatNumber("12");
    }

    @Test
    void getRiderHistory_counterpartyIsDriverName() {
        when(transactionRepository.findByRiderOrderByCreatedAtDesc(rider)).thenReturn(List.of(tx));

        List<TransactionResponse> history = historyService.getRiderHistory(rider);

        assertEquals(1, history.size());
        TransactionResponse row = history.get(0);
        assertEquals("Driver Ahmed", row.getCounterpartyName());
        assertEquals(10L, row.getTransactionId());
        assertEquals(25.0, row.getAmount());
        assertEquals("SUCCESS", row.getStatus());
        assertEquals("WALLET", row.getPaymentMethod());
        assertEquals(5L, row.getTripId());
        assertEquals("12", row.getSeatNumber());
    }

    @Test
    void getDriverHistory_counterpartyIsRiderName() {
        when(transactionRepository.findByDriverOrderByCreatedAtDesc(driver)).thenReturn(List.of(tx));

        List<TransactionResponse> history = historyService.getDriverHistory(driver);

        assertEquals(1, history.size());
        assertEquals("Sara Rider", history.get(0).getCounterpartyName());
    }

    @Test
    void getRiderHistory_transactionWithoutTrip_tripIdIsNull() {
        tx.setTrip(null);
        when(transactionRepository.findByRiderOrderByCreatedAtDesc(rider)).thenReturn(List.of(tx));

        List<TransactionResponse> history = historyService.getRiderHistory(rider);

        assertNull(history.get(0).getTripId());
    }

    @Test
    void getRiderHistory_empty_returnsEmptyList() {
        when(transactionRepository.findByRiderOrderByCreatedAtDesc(rider)).thenReturn(List.of());

        assertTrue(historyService.getRiderHistory(rider).isEmpty());
    }
}
