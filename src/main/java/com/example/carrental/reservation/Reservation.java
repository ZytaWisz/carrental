package com.example.carrental.reservation;

import com.example.carrental.common.CarType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservation")
@Getter
@Setter
@ToString
public class Reservation {
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Enumerated(EnumType.STRING)
    private CarType carType;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
