package com.flyaway.dto;

import java.time.LocalDateTime;

public class FlightResponseDTO {
    private String id;
    private String airlineName;
    private String flightNumber;
    private LocalDateTime estDepartureTime;
    private LocalDateTime estArrivalTime;
    private Integer availableSeats;

    public FlightResponseDTO() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAirlineName() { return airlineName; }
    public void setAirlineName(String airlineName) { this.airlineName = airlineName; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public LocalDateTime getEstDepartureTime() { return estDepartureTime; }
    public void setEstDepartureTime(LocalDateTime estDepartureTime) { this.estDepartureTime = estDepartureTime; }

    public LocalDateTime getEstArrivalTime() { return estArrivalTime; }
    public void setEstArrivalTime(LocalDateTime estArrivalTime) { this.estArrivalTime = estArrivalTime; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
}