package com.flyaway.service;

import com.flyaway.entity.Booking;
import com.flyaway.entity.Flight;
import com.flyaway.entity.User;
import com.flyaway.repository.BookingRepository;
import com.flyaway.repository.FlightRepository;
import com.flyaway.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, FlightRepository flightRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
    }

    public Booking bookFlight(String flightId, String userId) {
        // 1. Buscar vuelo
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        // 2. Buscar usuario
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // 3. Validar que haya asientos disponibles
        if (flight.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("No available seats on this flight");
        }

        // 4. Validar que el vuelo no haya salido ya
        if (flight.getEstDepartureTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book a past flight");
        }

        // 5. Restar un asiento
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        // 6. Crear booking
        Booking booking = new Booking(
                flight.getId(),
                flight.getFlightNumber(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                LocalDateTime.now()
        );

        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByCustomer(String customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    public String generateEmailFile(Booking booking, Flight flight) {
        String fileName = "flight_booking_email_" + booking.getId() + ".txt";
        String content = "Hello " + booking.getCustomerFirstName() + " " + booking.getCustomerLastName() + ",\n\n" +
                "Your booking was successful!\n\n" +
                "The booking is for flight " + booking.getFlightNumber() +
                " with departure date of " + flight.getEstDepartureTime().toString() + "Z" +
                " and arrival date of " + flight.getEstArrivalTime().toString() + "Z" +
                ".\n\n" +
                "The booking was registered at " + booking.getBookingDate().toString() + "Z" +
                ".\n\n" +
                "Bon Voyage!\n" +
                "Fly Away Travel";

        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of(fileName), content);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write email file", e);
        }

        return fileName;
    }
}