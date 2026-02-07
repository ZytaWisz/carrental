package com.example.carrental;

import com.example.carrental.availability.AvailabilityListener;
import com.example.carrental.common.CarType;
import com.example.carrental.reservation.CarReservedEvent;
import com.example.carrental.fleet.CarFleet;
import com.example.carrental.fleet.CarFleetRepository;
import com.example.carrental.reservation.Reservation;
import com.example.carrental.reservation.ReservationRepository;
import com.example.carrental.reservation.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationServiceTest {

    @MockitoBean
    private AvailabilityListener availabilityListener;

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    CarFleetRepository fleetRepository;

    @BeforeEach
    void cleanDatabase() {
        reservationRepository.deleteAll();
        fleetRepository.deleteAll();
    }

    @Test
    void shouldReserveCarWhenAvailable() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);

        reservationService.reserve(CarType.SEDAN, start, 2);

        // Verify reservation was saved to database
        assertEquals(1, reservationRepository.count());
        Reservation reservation = reservationRepository.findAll().get(0);
        assertEquals(CarType.SEDAN, reservation.getCarType());
        assertEquals(start, reservation.getStartDate());
        assertEquals(start.plusDays(2), reservation.getEndDate());

        // Verify event was published
        verify(availabilityListener, timeout(1000)).handle(any(CarReservedEvent.class));
    }

    @Test
    void shouldFailWhenNoCarsAvailable() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);

        // First reservation should succeed
        reservationService.reserve(CarType.SEDAN, start, 2);

        assertEquals(1, reservationRepository.count(), "First reservation should be saved to database");

        // Second overlapping reservation should fail
        assertThrows(IllegalStateException.class,
            () -> reservationService.reserve(CarType.SEDAN, start.plusHours(1), 2),
            "Should throw exception when no cars available");

        // Verify only first reservation was saved
        assertEquals(1, reservationRepository.count(), "Second reservation should not be saved");

        // Verify event was published only once (for the first successful reservation)
        verify(availabilityListener, timeout(1000).times(1)).handle(any(CarReservedEvent.class));
    }

    @Test
    void shouldAllowReservationForDifferentCarTypes() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.save(sedan);

        CarFleet suv = new CarFleet();
        suv.setType(CarType.SUV);
        suv.setTotalCars(1);
        fleetRepository.saveAndFlush(suv);

        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);

        reservationService.reserve(CarType.SEDAN, start, 2);
        reservationService.reserve(CarType.SUV, start, 2);

        // Verify both reservations were saved
        assertEquals(2, reservationRepository.count(), "Both reservations for different car types should be saved");

        // Verify event was published twice (once for each car type)
        verify(availabilityListener, timeout(1000).times(2)).handle(any(CarReservedEvent.class));
    }

    @Test
    void shouldAllowReservationWhenPreviousEnded() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start1 = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);
        LocalDateTime start2 = start1.plusDays(3); // Starts after first reservation ends

        reservationService.reserve(CarType.SEDAN, start1, 2); // Days 1-3
        reservationService.reserve(CarType.SEDAN, start2, 2); // Days 4-6 (no overlap)

        // Verify both reservations were saved
        assertEquals(2, reservationRepository.count(), "Both non-overlapping reservations should be saved");

        // Verify event was published twice (once for each reservation)
        verify(availabilityListener, timeout(1000).times(2)).handle(any(CarReservedEvent.class));
    }

    @Test
    void shouldFailWhenCarTypeNotInFleet() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);

        // Try to reserve a car type that doesn't exist in fleet
        assertThrows(IllegalStateException.class,
            () -> reservationService.reserve(CarType.VAN, start, 2),
            "Should throw exception when car type not in fleet");

        // Verify no reservation was created
        assertEquals(0, reservationRepository.count(), "No reservation should be created for non-existent car type");

        // Verify event was never published (reservation failed)
        verify(availabilityListener, never()).handle(any(CarReservedEvent.class));
    }
}
