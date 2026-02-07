package com.example.carrental.fleet;

import com.example.carrental.common.CarType;
import com.example.carrental.reservation.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CarFleetService {

    private final CarFleetRepository fleetRepository;
    private final ReservationRepository reservationRepository;

    public CarFleetService(CarFleetRepository fleetRepository, ReservationRepository reservationRepository) {
        this.fleetRepository = fleetRepository;
        this.reservationRepository = reservationRepository;
    }

    public int getAvailableCars(CarType type, LocalDateTime start, LocalDateTime end) {
        int reservedCount = reservationRepository.countOverlapping(type, start, end);
        int totalCars = fleetRepository.findAll().stream()
                .filter(f -> f.getType() == type)
                .mapToInt(CarFleet::getTotalCars)
                .sum();

        return totalCars - reservedCount;
    }
}
