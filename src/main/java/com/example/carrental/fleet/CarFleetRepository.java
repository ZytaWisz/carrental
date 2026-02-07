package com.example.carrental.fleet;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarFleetRepository extends JpaRepository<CarFleet, UUID> {
}
