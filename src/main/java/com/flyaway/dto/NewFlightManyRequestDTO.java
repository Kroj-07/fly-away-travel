package com.flyaway.dto;

import java.util.List;

public class NewFlightManyRequestDTO {
    private List<NewFlightRequestDTO> flights;

    public NewFlightManyRequestDTO() {}

    public List<NewFlightRequestDTO> getFlights() { return flights; }
    public void setFlights(List<NewFlightRequestDTO> flights) { this.flights = flights; }
}