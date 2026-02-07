package com.example.carrental;

import com.example.carrental.common.CarType;
import com.example.carrental.fleet.CarFleet;
import com.example.carrental.fleet.CarFleetRepository;
import com.example.carrental.reservation.Reservation;
import com.example.carrental.reservation.ReservationRepository;
import com.example.carrental.reservation.ReservationService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.events.core.EventPublicationRepository;
import org.springframework.modulith.events.core.TargetEventPublication;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional

class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    CarFleetRepository fleetRepository;

    @Autowired
    private EventPublicationRepository eventPublicationRepository;

    @BeforeEach
    void cleanDatabase() {
        reservationRepository.deleteAll();
        fleetRepository.deleteAll();
        eventPublicationRepository.deleteCompletedPublications();
    }

    @Test
    void shouldReserveCarWhenAvailable() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        reservationService.reserve(CarType.SEDAN, start, 2);

        assertEquals(1, reservationRepository.count());
        Reservation reservation = reservationRepository.findAll().get(0);
        assertEquals(CarType.SEDAN, reservation.getCarType());
        assertEquals(start, reservation.getStartDate());
        assertEquals(start.plusDays(2), reservation.getEndDate());

        List<TargetEventPublication> events = eventPublicationRepository.findCompletedPublications();
        assertEquals(1, events.size());

    }

    @Test
    void shouldFailWhenNoCarsAvailable() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        reservationService.reserve(CarType.SEDAN, start, 2);

        assertThrows(IllegalStateException.class, () ->
                reservationService.reserve(CarType.SEDAN, start.plusHours(1), 2));

        List<TargetEventPublication> events = eventPublicationRepository.findCompletedPublications();
        assertEquals(1, events.size());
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

        LocalDateTime start = LocalDateTime.now().plusDays(1);

        reservationService.reserve(CarType.SEDAN, start, 2);
        reservationService.reserve(CarType.SUV, start, 2);

        assertEquals(2, reservationRepository.count());

        List<TargetEventPublication> events = eventPublicationRepository.findCompletedPublications();
        assertEquals(2, events.size());
    }

    @Test
    void shouldAllowReservationWhenPreviousEnded() {
        CarFleet sedan = new CarFleet();
        sedan.setType(CarType.SEDAN);
        sedan.setTotalCars(1);
        fleetRepository.saveAndFlush(sedan);

        LocalDateTime start1 = LocalDateTime.now().plusDays(1);
        LocalDateTime start2 = start1.plusDays(3);

        reservationService.reserve(CarType.SEDAN, start1, 2);
        reservationService.reserve(CarType.SEDAN, start2, 2);

        assertEquals(2, reservationRepository.count());

        List<TargetEventPublication> events = eventPublicationRepository.findCompletedPublications();
        assertEquals(2, events.size());
    }

    @Test
    void shouldFailWhenCarTypeNotInFleet() {
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        assertThrows(IllegalStateException.class, () ->
                reservationService.reserve(CarType.VAN, start, 2));

        List<TargetEventPublication> events = eventPublicationRepository.findCompletedPublications();
        assertEquals(0, events.size());
    }
}
