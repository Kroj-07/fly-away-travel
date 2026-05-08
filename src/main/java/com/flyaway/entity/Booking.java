package com.flyaway.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String flightId;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private String customerId;

    @Column(nullable = false)
    private String customerFirstName;

    @Column(nullable = false)
    private String customerLastName;

    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @Column(nullable = false)
    private LocalDateTime estDepartureTime;

    @Column(nullable = false)
    private LocalDateTime estArrivalTime;

    public Booking() {}

    public Booking(String flightId, String flightNumber, String customerId,
                   String customerFirstName, String customerLastName, LocalDateTime bookingDate,
                   LocalDateTime estDepartureTime, LocalDateTime estArrivalTime ) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.customerId = customerId;
        this.customerFirstName = customerFirstName;
        this.customerLastName = customerLastName;
        this.bookingDate = bookingDate;
        this.estDepartureTime= estDepartureTime;
        this.estArrivalTime= estArrivalTime;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFlightId() { return flightId; }
    public void setFlightId(String flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerFirstName() { return customerFirstName; }
    public void setCustomerFirstName(String customerFirstName) { this.customerFirstName = customerFirstName; }

    public String getCustomerLastName() { return customerLastName; }
    public void setCustomerLastName(String customerLastName) { this.customerLastName = customerLastName; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public LocalDateTime getEstDepartureTime() { return estDepartureTime; }
    public void setEstDepartureTime(LocalDateTime estDepartureTime) { this.estDepartureTime = estDepartureTime; }

    public LocalDateTime getEstArrivalTime() { return estArrivalTime; }
    public void setEstArrivalTime(LocalDateTime estArrivalTime) { this.estArrivalTime = estArrivalTime; }
}