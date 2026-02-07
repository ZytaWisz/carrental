package com.example.carrental.common;

import java.time.LocalDateTime;
import java.util.UUID;

public record CarReservedEvent(UUID reservationId,
                               CarType carType,
                               LocalDateTime startDate,
                               LocalDateTime endDate) {
}
