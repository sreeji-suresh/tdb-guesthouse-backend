package com.example.guesthouse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "inventory_id", nullable = false) private NightlyInventory inventory;
    @Column(nullable = false, length = 120) private String devoteeName;
    @Column(nullable = false, length = 20) private String phoneNumber;
    @Column(nullable = false) private int numberOfRooms;
    @Column(nullable = false) private LocalDateTime bookedAt;
    protected Booking() {}
    public Booking(NightlyInventory inventory, String devoteeName, String phoneNumber, int numberOfRooms) {
        this.inventory = inventory; this.devoteeName = devoteeName; this.phoneNumber = phoneNumber;
        this.numberOfRooms = numberOfRooms; this.bookedAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public NightlyInventory getInventory() { return inventory; }
    public String getDevoteeName() { return devoteeName; }
    public String getPhoneNumber() { return phoneNumber; }
    public int getNumberOfRooms() { return numberOfRooms; }
    public LocalDateTime getBookedAt() { return bookedAt; }
}
