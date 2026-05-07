package com.flyaway.controller;

import com.flyaway.dto.NewFlightRequestDTO;
import com.flyaway.dto.NewIdDTO;
import com.flyaway.entity.Flight;
import com.flyaway.repository.FlightRepository;
import com.flyaway.service.FlightService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.flyaway.dto.NewFlightManyRequestDTO;
import com.flyaway.dto.NewFlightManyResponseDTO;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/flights")
public class FlightController {

    private final FlightService flightService;
    private final FlightRepository flightRepository;

    public FlightController(FlightService flightService, FlightRepository flightRepository) {
        this.flightService = flightService;
        this.flightRepository = flightRepository;
    }

    // POST /flights/create - publico
    @PostMapping("/create")
    public ResponseEntity<NewIdDTO> create(@RequestBody NewFlightRequestDTO newFlight) {
        Flight flight = flightService.createFlight(newFlight);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new NewIdDTO(flight.getId()));
    }

    // GET /flights/search - PROTEGIDO
    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) String airlineName,
            @RequestParam(required = false) String estDepartureTimeFrom,
            @RequestParam(required = false) String estDepartureTimeTo) {
        List<Flight> results = flightService.searchFlights(
                flightNumber, airlineName, estDepartureTimeFrom, estDepartureTimeTo);

        return ResponseEntity.ok(results);
    }

    // GET /flights/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Flight> getFlightById(@PathVariable String id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found with id: " + id));
        return ResponseEntity.ok(flight);
    }

    @PostMapping("/create-many")
    public ResponseEntity<NewFlightManyResponseDTO> createMany(@RequestBody NewFlightManyRequestDTO requestDTO) {
        List<Flight> flights = flightService.createManyFlights(requestDTO.getFlights());
        List<String> ids = new ArrayList<>();
        for (Flight f : flights) {
            ids.add(f.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new NewFlightManyResponseDTO(ids));
    }


}