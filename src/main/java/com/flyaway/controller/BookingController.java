package com.flyaway.controller;

import com.flyaway.dto.FlightBookRequestDTO;
import com.flyaway.dto.NewIdDTO;
import com.flyaway.entity.Booking;
import com.flyaway.repository.BookingRepository;
import com.flyaway.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flights")
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    // POST /flights/book
    @PostMapping("/book")
    public ResponseEntity<NewIdDTO> book(@RequestBody FlightBookRequestDTO requestDTO,
                                         HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Booking booking = bookingService.bookFlight(requestDTO.getFlightId(), userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new NewIdDTO(booking.getId()));
    }

    // GET /flight/book/{id}
    @GetMapping("/book/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable String id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + id));
        return ResponseEntity.ok(booking);
    }
}