package com.flyaway.repository;

import com.flyaway.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, String> {

    // Buscar por número de vuelo exacto
    Flight findByFlightNumber(String flightNumber);

    // Verificar si existe un número de vuelo
    boolean existsByFlightNumber(String flightNumber);

    // Buscar por coincidencia parcial en número de vuelo (LIKE %...%)
    List<Flight> findByFlightNumberContainingIgnoreCase(String flightNumber);

    // Buscar por coincidencia parcial en aerolínea (LIKE %...%)
    List<Flight> findByAirlineNameContainingIgnoreCase(String airlineName);

    // Buscar por rango de fechas de salida (inclusive)
    List<Flight> findByEstDepartureTimeBetween(LocalDateTime from, LocalDateTime to);

    // Buscar por número de vuelo parcial Y aerolínea parcial Y rango de fechas
    List<Flight> findByFlightNumberContainingIgnoreCaseAndAirlineNameContainingIgnoreCaseAndEstDepartureTimeBetween(
            String flightNumber, String airlineName, LocalDateTime from, LocalDateTime to);

    // Buscar por flightNumber parcial Y airlineName parcial (sin fechas)
    List<Flight> findByFlightNumberContainingIgnoreCaseAndAirlineNameContainingIgnoreCase(
            String flightNumber, String airlineName);
}