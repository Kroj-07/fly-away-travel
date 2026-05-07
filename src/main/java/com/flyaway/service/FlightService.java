package com.flyaway.service;

import com.flyaway.dto.NewFlightRequestDTO;
import com.flyaway.entity.Flight;
import com.flyaway.repository.FlightRepository;
import org.springframework.stereotype.Service;
import com.flyaway.entity.Flight;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import com.flyaway.dto.NewFlightRequestDTO;
import java.util.ArrayList;

import java.time.LocalDateTime;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    // Inyección por constructor
    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public Flight createFlight(NewFlightRequestDTO dto) {
        // 1. Validar campos obligatorios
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

        // 2. Validar formato del número de vuelo (A-Z, 0-9, máximo 6 caracteres)
        String flightNumber = dto.getFlightNumber().trim().toUpperCase();
        if (flightNumber.length() > 6) {
            throw new IllegalArgumentException("Flight number must be 6 characters max");
        }
        if (!flightNumber.matches("^[A-Z0-9]+$")) {
            throw new IllegalArgumentException("Flight number must contain only A-Z and 0-9");
        }

        // 3. Validar que la salida sea antes que la llegada
        if (!dto.getEstDepartureTime().isBefore(dto.getEstArrivalTime())) {
            throw new IllegalArgumentException("Departure time must be before arrival time");
        }

        // 4. Validar asientos positivos
        if (dto.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("Available seats must be greater than 0");
        }

        // 5. Validar que el número de vuelo sea único
        if (flightRepository.existsByFlightNumber(flightNumber)) {
            throw new IllegalArgumentException("Flight number already exists");
        }

        // 6. Crear y guardar el vuelo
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
            // Búsqueda por fechas (Nice-to-Have)
            LocalDateTime from = hasDateFrom ? LocalDateTime.parse(estDepartureTimeFrom) : LocalDateTime.MIN;
            LocalDateTime to = hasDateTo ? LocalDateTime.parse(estDepartureTimeTo) : LocalDateTime.MAX;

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
            // Ambos: flightNumber Y airlineName
            results = flightRepository.findByFlightNumberContainingIgnoreCaseAndAirlineNameContainingIgnoreCase(
                    flightNumber, airlineName);
        } else if (hasFlightNumber) {
            // Solo flightNumber parcial
            results = flightRepository.findByFlightNumberContainingIgnoreCase(flightNumber);
        } else if (hasAirlineName) {
            // Solo airlineName parcial
            results = flightRepository.findByAirlineNameContainingIgnoreCase(airlineName);
        } else {
            // Sin filtros: devolver todos
            results = flightRepository.findAll();
        }

        return results;


    }
    public List<Flight> createManyFlights(List<NewFlightRequestDTO> flightDTOs) {
        List<Flight> created = new java.util.ArrayList<>();
        for (NewFlightRequestDTO dto : flightDTOs) {
            created.add(createFlight(dto));
        }
        return created;
    }

}