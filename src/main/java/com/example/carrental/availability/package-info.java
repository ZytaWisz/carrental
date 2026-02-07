/**
 * Availability module - Handles notifications about car availability changes.
 *
 * Listens to:
 * - CarReservedEvent (from reservation module)
 */
@org.springframework.modulith.ApplicationModule(
    displayName = "Availability Tracking"
)
package com.example.carrental.availability;
