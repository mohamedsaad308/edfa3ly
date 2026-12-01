package com.edfaaly.backend.service;

import com.edfaaly.backend.dto.FeedbackRequest;
import com.edfaaly.backend.dto.FeedbackResponse;
import com.edfaaly.backend.model.Feedback;
import com.edfaaly.backend.model.Transaction;
import com.edfaaly.backend.model.User;
import com.edfaaly.backend.repository.FeedbackRepository;
import com.edfaaly.backend.repository.TransactionRepository;
import com.edfaaly.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock private FeedbackRepository feedbackRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private FeedbackService feedbackService;

    private User rider;
    private User driver;
    private Transaction tx;
    private FeedbackRequest request;

    @BeforeEach
    void setUp() {
        rider = new User();
        rider.setId(1L);
        rider.setFullName("Sara Rider");

        driver = new User();
        driver.setId(2L);
        driver.setFullName("Driver Ahmed");

        tx = new Transaction();
        tx.setId(10L);
        tx.setRider(rider);
        tx.setDriver(driver);

        request = new FeedbackRequest();
        request.setTransactionId(10L);
        request.setRating(5);
        request.setComment("Great ride");
    }

    @Test
    void submit_firstRating_setsAverageAndCount() {
        driver.setRatingAvg(null);
        driver.setRatingCount(null);
        when(transactionRepository.findById(10L)).thenReturn(Optional.of(tx));

        feedbackService.submit(rider, request);

        ArgumentCaptor<Feedback> feedbackCaptor = ArgumentCaptor.forClass(Feedback.class);
        verify(feedbackRepository).save(feedbackCaptor.capture());
        assertEquals(5, feedbackCaptor.getValue().getRating());
        assertEquals("Great ride", feedbackCaptor.getValue().getComment());
        assertSame(tx, feedbackCaptor.getValue().getTransaction());

        assertEquals(5.0, driver.getRatingAvg());
        assertEquals(1, driver.getRatingCount());
        verify(userRepository).save(driver);
    }

    @Test
    void submit_additionalRating_recalculatesRunningAverage() {
        driver.setRatingAvg(4.0);
        driver.setRatingCount(2);
        when(transactionRepository.findById(10L)).thenReturn(Optional.of(tx));

        feedbackService.submit(rider, request); // new rating = 5

        // (4.0 * 2 + 5) / 3 = 4.333...
        assertEquals(13.0 / 3.0, driver.getRatingAvg(), 0.0001);
        assertEquals(3, driver.getRatingCount());
        verify(userRepository).save(driver);
    }

    @Test
    void submit_transactionNotFound_throws() {
        when(transactionRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> feedbackService.submit(rider, request));
        verify(feedbackRepository, never()).save(any());
    }

    @Test
    void submit_transactionBelongsToAnotherRider_throws() {
        User otherRider = new User();
        otherRider.setId(9L);
        tx.setRider(otherRider);

        when(transactionRepository.findById(10L)).thenReturn(Optional.of(tx));

        assertThrows(IllegalArgumentException.class, () -> feedbackService.submit(rider, request));
        verify(feedbackRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void getForDriver_mapsFeedbacksToResponses() {
        Feedback feedback = new Feedback();
        feedback.setRider(rider);
        feedback.setRating(4);
        feedback.setComment("Good");

        when(feedbackRepository.findByDriverOrderByCreatedAtDesc(driver)).thenReturn(List.of(feedback));

        List<FeedbackResponse> responses = feedbackService.getForDriver(driver);

        assertEquals(1, responses.size());
        assertEquals("Sara Rider", responses.get(0).getRiderName());
        assertEquals(4, responses.get(0).getRating());
        assertEquals("Good", responses.get(0).getComment());
    }
}
