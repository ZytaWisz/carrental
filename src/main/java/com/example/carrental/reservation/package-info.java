/**
 * Reservation module - Core domain for car reservations.
 *
 * Publishes:
 * - CarReservedEvent - when a reservation is successfully created
 *
 * Dependencies:
 * - fleet module - for checking car availability
 */
@org.springframework.modulith.ApplicationModule(
    displayName = "Reservation Management"
)
package com.example.carrental.reservation;
