package com.example.carrental;

import com.example.carrental.common.CarType;
import com.example.carrental.fleet.CarFleet;
import com.example.carrental.fleet.CarFleetRepository;
import com.example.carrental.reservation.CarReservedEvent;
import com.example.carrental.reservation.Reservation;
import com.example.carrental.reservation.ReservationRepository;
import com.example.carrental.reservation.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.PublishedEvents;
import org.springframework.test.annotation.Commit;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ApplicationModuleTest(module = "reservation",
        extraIncludes = {"fleet"})
@Commit
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    CarFleetRepository fleetRepository;

    @Autowired
    PublishedEvents events;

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
        Reservation reservation = reservationRepository.findAll().getFirst();
        assertEquals(CarType.SEDAN, reservation.getCarType());
        assertEquals(start, reservation.getStartDate());
        assertEquals(start.plusDays(2), reservation.getEndDate());

        // Verify event was published only once
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start)
                        .spliterator(), false)
                .count());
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
        LocalDateTime secondStart = start.plusHours(1);
        assertThrows(IllegalStateException.class,
                () -> reservationService.reserve(CarType.SEDAN, secondStart, 2));

        // Verify only first reservation was saved
        assertEquals(1, reservationRepository.count(), "Second reservation should not be saved");

        // Verify event was published only once
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start)
                        .spliterator(), false)
                .count());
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
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start)
                        .spliterator(), false)
                .count());
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SUV)
                        .matchingValue(CarReservedEvent::startDate, start)
                        .spliterator(), false)
                .count());
        assertEquals(2, reservationRepository.count(), "Both reservations for different car types should be saved");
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
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start1)
                        .spliterator(), false)
                .count());
        assertEquals(1, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start2)
                        .spliterator(), false)
                .count());
    }

    @Test
    void shouldFailWhenCarTypeNotInFleet() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.MICROS);

        // Try to reserve a car type that doesn't exist in fleet
        assertThrows(IllegalStateException.class,
                () -> reservationService.reserve(CarType.VAN, start, 2));

        // Verify no reservation was created
        assertEquals(0, reservationRepository.count(), "No reservation should be created for non-existent car type");

        // Verify event was never published (reservation failed)
        assertEquals(0, StreamSupport.stream(events
                        .ofType(CarReservedEvent.class)
                        .matchingValue(CarReservedEvent::carType, CarType.SEDAN)
                        .matchingValue(CarReservedEvent::startDate, start)
                        .spliterator(), false)
                .count());
    }
}
