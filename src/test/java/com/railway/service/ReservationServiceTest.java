package com.railway.service;

import com.railway.model.Reservation;
import com.railway.model.Train;
import com.railway.model.User;
import com.railway.repository.ReservationRepository;
import com.railway.repository.TrainRepository;
import com.railway.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private TrainRepository trainRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void authenticateTrimsUsernameAndChecksPassword() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(new User("admin", "admin123", "ADMIN")));

        assertTrue(reservationService.authenticate(" admin ", "admin123"));
        assertFalse(reservationService.authenticate("admin", "wrong"));
        assertFalse(reservationService.authenticate(null, "admin123"));
    }

    @Test
    void createReservationUsesStoredTrainNameAndParsedJourneyDate() {
        LocalDate journeyDate = LocalDate.now().plusDays(1);
        when(trainRepository.findByNumber("12002"))
                .thenReturn(Optional.of(new Train("12002", "Bhopal Shatabdi")));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation reservation = reservationService.createReservation(
                "  Passenger  ", "12002", "Ignored name", "Sleeper (SL)",
                journeyDate.format(DateTimeFormatter.ofPattern("dd-MM-uuuu")),
                "Bhopal", "Delhi"
        );

        assertEquals("Passenger", reservation.getPassenger());
        assertEquals("Bhopal Shatabdi", reservation.getTrainName());
        assertEquals(journeyDate, reservation.getJourneyDate());
        assertTrue(reservation.getPnr().startsWith("RE"));
        verify(reservationRepository).save(reservation);
    }

    @Test
    void createReservationRejectsInvalidAndPastDates() {
        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(
                "Passenger", "12002", "Train", "Sleeper (SL)", "not-a-date", "Bhopal", "Delhi"
        ));

        String yesterday = LocalDate.now().minusDays(1)
                .format(DateTimeFormatter.ofPattern("dd-MM-uuuu"));
        assertThrows(IllegalArgumentException.class, () -> reservationService.createReservation(
                "Passenger", "12002", "Train", "Sleeper (SL)", yesterday, "Bhopal", "Delhi"
        ));
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void cancelReservationDeletesMatchingReservation() {
        Reservation reservation = new Reservation(
                "RE123", "Passenger", "12002", "Bhopal Shatabdi", "Sleeper (SL)",
                LocalDate.now().plusDays(1), "Bhopal", "Delhi"
        );
        when(reservationRepository.findByPnr("RE123")).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation("RE123");

        verify(reservationRepository).delete(reservation);
    }
}
