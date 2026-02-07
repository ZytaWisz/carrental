package com.example.carrental.reservation;

import com.example.carrental.common.CarType;

import java.time.LocalDateTime;
import java.util.UUID;

public record CarReservedEvent(UUID reservationId,
                               CarType carType,
                               LocalDateTime startDate,
                               LocalDateTime endDate) {
}
