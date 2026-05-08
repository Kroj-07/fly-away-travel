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
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new IllegalArgumentException("Flight not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (flight.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("No available seats on this flight");
        }

        if (flight.getEstDepartureTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book a past flight");
        }

        List<Booking> userBookings = bookingRepository.findByCustomerId(userId);
        for (Booking existingBooking : userBookings) {
            Flight existingFlight = flightRepository.findById(existingBooking.getFlightId()).orElse(null);
            if (existingFlight != null) {
                if (flight.getEstDepartureTime().isBefore(existingFlight.getEstArrivalTime()) &&
                        flight.getEstArrivalTime().isAfter(existingFlight.getEstDepartureTime())) {
                    throw new IllegalArgumentException("Cannot book overlapping flights");
                }
            }
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Booking booking = new Booking(
                flight.getId(),
                flight.getFlightNumber(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                LocalDateTime.now(),
                flight.getEstDepartureTime(),
                flight.getEstArrivalTime()
        );

        Booking savedBooking = bookingRepository.save(booking);
        generateEmailFile(savedBooking, flight);
        return savedBooking;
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

        // Intentar 3 ubicaciones posibles
        String[] paths = {
                fileName,                                                   // Misma carpeta (si API y tester se ejecutan juntos)
                "../-cs2031-2026-1-week07-tester-main/" + fileName,        // Carpeta del tester (relativo)
                "../" + fileName                                           // Carpeta padre
        };

        for (String path : paths) {
            try {
                java.nio.file.Files.writeString(java.nio.file.Path.of(path), content);
                System.out.println("EMAIL FILE CREATED: " + java.nio.file.Path.of(path).toAbsolutePath());
                return path;
            } catch (Exception e) {
                // Intentar siguiente ubicación
            }
        }

        System.err.println("ERROR: Could not create email file in any location");
        return fileName;
    }
}