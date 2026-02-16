package com.example.carrental.reservation;

import com.example.carrental.common.CarType;
import com.example.carrental.fleet.CarFleet;
import com.example.carrental.fleet.CarFleetRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Transactional

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CarFleetRepository fleetRepository;
    private final ApplicationEventPublisher events;

    public ReservationService(ReservationRepository reservationRepository,
                              CarFleetRepository fleetRepository,
                              ApplicationEventPublisher events) {
        this.reservationRepository = reservationRepository;
        this.fleetRepository = fleetRepository;
        this.events = events;
    }

    public void reserve(CarType type, LocalDateTime start, int days) {
        LocalDateTime end = start.plusDays(days);

        int reservedCount = reservationRepository.countOverlapping(type, start, end);
        int availableCars = fleetRepository.findAll().stream()
                .filter(f -> f.getType() == type)
                .mapToInt(CarFleet::getTotalCars)
                .sum();

        if (reservedCount >= availableCars) {
            throw new IllegalStateException("No cars available for this period");
        }

        Reservation reservation = new Reservation();
        reservation.setCarType(type);
        reservation.setStartDate(start);
        reservation.setEndDate(end);

        reservationRepository.save(reservation);

        events.publishEvent(new CarReservedEvent(
                reservation.getId(),
                type,
                start,
                end
        ));
    }
}
