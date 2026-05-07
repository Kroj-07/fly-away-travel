package com.flyaway.dto;

import java.util.List;

public class FlightSearchResponseDTO {
    private List<FlightResponseDTO> flights;

    public FlightSearchResponseDTO() {}

    public FlightSearchResponseDTO(List<FlightResponseDTO> flights) {
        this.flights = flights;
    }

    public List<FlightResponseDTO> getFlights() { return flights; }
    public void setFlights(List<FlightResponseDTO> flights) { this.flights = flights; }
}