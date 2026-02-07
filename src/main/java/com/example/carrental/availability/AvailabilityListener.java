package com.example.carrental.availability;

import com.example.carrental.common.CarReservedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
@Slf4j
@Component
public class AvailabilityListener {

    @EventListener
    public void handle(CarReservedEvent event) {
        log.info("Car reserved: {} from {} to {}",
                event.carType(),
                event.startDate(),
                event.endDate());
    }
}
