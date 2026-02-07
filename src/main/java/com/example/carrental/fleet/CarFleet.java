package com.example.carrental.fleet;

import com.example.carrental.common.CarType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "car_fleet")
@ToString
@Getter
@Setter
public class CarFleet {

        @Id
        @UuidGenerator
        @Setter(AccessLevel.NONE)
        private UUID id;

        @Enumerated(EnumType.STRING)
        private CarType type;

        private int totalCars;
}
