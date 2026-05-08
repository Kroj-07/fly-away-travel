package com.flyaway.service;

import com.flyaway.dto.NewFlightRequestDTO;
import com.flyaway.entity.Flight;
import com.flyaway.repository.FlightRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.ArrayList;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public Flight createFlight(NewFlightRequestDTO dto) {
        if (dto.getAirlineName() == null || dto.getAirlineName().isBlank()) {
            throw new IllegalArgumentException("Airline name is required");
        }
        if (dto.getFlightNumber() == null || dto.getFlightNumber().isBlank()) {
            throw new IllegalArgumentException("Flight number is required");
        }
        if (dto.getEstDepartureTime() == null) {
            throw new IllegalArgumentException("Estimated departure time is required");
        }
        if (dto.getEstArrivalTime() == null) {
            throw new IllegalArgumentException("Estimated arrival time is required");
        }
        if (dto.getAvailableSeats() == null) {
            throw new IllegalArgumentException("Available seats is required");
        }

        String flightNumber = dto.getFlightNumber().trim().toUpperCase();
        if (flightNumber.length() > 6) {
            throw new IllegalArgumentException("Flight number must be 6 characters max");
        }
        if (!flightNumber.matches("^[A-Z]{2,3}[0-9]{3}$")) {
            throw new IllegalArgumentException("Flight number must be 2-3 letters followed by 3 digits (e.g. AA448)");
        }

        if (!dto.getEstDepartureTime().isBefore(dto.getEstArrivalTime())) {
            throw new IllegalArgumentException("Departure time must be before arrival time");
        }

        if (dto.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("Available seats must be greater than 0");
        }

        if (flightRepository.existsByFlightNumber(flightNumber)) {
            throw new IllegalArgumentException("Flight number already exists");
        }

        Flight flight = new Flight(
                dto.getAirlineName().trim(),
                flightNumber,
                dto.getEstDepartureTime(),
                dto.getEstArrivalTime(),
                dto.getAvailableSeats()
        );

        return flightRepository.save(flight);
    }

    public List<Flight> searchFlights(String flightNumber, String airlineName,
                                      String estDepartureTimeFrom, String estDepartureTimeTo) {
        List<Flight> results;

        boolean hasFlightNumber = flightNumber != null && !flightNumber.isBlank();
        boolean hasAirlineName = airlineName != null && !airlineName.isBlank();
        boolean hasDateFrom = estDepartureTimeFrom != null && !estDepartureTimeFrom.isBlank();
        boolean hasDateTo = estDepartureTimeTo != null && !estDepartureTimeTo.isBlank();

        if (hasDateFrom || hasDateTo) {
            LocalDateTime from = hasDateFrom ? parseDate(estDepartureTimeFrom) : LocalDateTime.MIN;
            LocalDateTime to = hasDateTo ? parseDate(estDepartureTimeTo) : LocalDateTime.MAX;

            if (hasFlightNumber && hasAirlineName) {
                results = flightRepository.findByFlightNumberContainingIgnoreCaseAndAirlineNameContainingIgnoreCaseAndEstDepartureTimeBetween(
                        flightNumber, airlineName, from, to);
            } else if (hasFlightNumber) {
                results = flightRepository.findByFlightNumberContainingIgnoreCase(flightNumber);
                results = results.stream()
                        .filter(f -> !f.getEstDepartureTime().isBefore(from) && !f.getEstDepartureTime().isAfter(to))
                        .collect(Collectors.toList());
            } else if (hasAirlineName) {
                results = flightRepository.findByAirlineNameContainingIgnoreCase(airlineName);
                results = results.stream()
                        .filter(f -> !f.getEstDepartureTime().isBefore(from) && !f.getEstDepartureTime().isAfter(to))
                        .collect(Collectors.toList());
            } else {
                results = flightRepository.findByEstDepartureTimeBetween(from, to);
            }
        } else if (hasFlightNumber && hasAirlineName) {
            results = flightRepository.findByFlightNumberContainingIgnoreCaseAndAirlineNameContainingIgnoreCase(
                    flightNumber, airlineName);
        } else if (hasFlightNumber) {
            results = flightRepository.findByFlightNumberContainingIgnoreCase(flightNumber);
        } else if (hasAirlineName) {
            results = flightRepository.findByAirlineNameContainingIgnoreCase(airlineName);
        } else {
            results = flightRepository.findAll();
        }

        return results;
    }

    private LocalDateTime parseDate(String dateStr) {
        try {
            String cleaned = dateStr.replace("Z", "");
            return LocalDateTime.parse(cleaned);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format: " + dateStr);
        }
    }

    public List<Flight> createManyFlights(List<NewFlightRequestDTO> flightDTOs) {
        List<Flight> created = new ArrayList<>();
        for (NewFlightRequestDTO dto : flightDTOs) {
            created.add(createFlight(dto));
        }
        return created;
    }
}