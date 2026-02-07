package com.example.carrental.reservation;

import com.example.carrental.common.CarType;
import org.jmolecules.event.annotation.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;

@DomainEvent
public record CarReservedEvent(UUID reservationId,
                               CarType carType,
                               LocalDateTime startDate,
                               LocalDateTime endDate) {
}
