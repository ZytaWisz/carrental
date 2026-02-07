package com.example.carrental.availability;

import com.example.carrental.reservation.CarReservedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AvailabilityListener {

    @ApplicationModuleListener
    public void handle(CarReservedEvent event) {
        log.info("Car reserved: {} from {} to {}",
                event.carType(),
                event.startDate(),
                event.endDate());
    }
}
