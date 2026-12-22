package com.example.guesthouse.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@org.hibernate.annotations.Check(constraints = "booked_rooms >= 0 AND booked_rooms <= total_rooms")
@Table(name = "nightly_inventory", uniqueConstraints = @UniqueConstraint(name = "uk_inventory_room_type_night", columnNames = {"room_type_id", "night_date"}))
public class NightlyInventory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "room_type_id", nullable = false) private RoomType roomType;
    @Column(name = "night_date", nullable = false) private LocalDate night;
    @Column(name = "check_in_time", nullable = false) private LocalTime checkInTime;
    @Column(name = "total_rooms", nullable = false) private int totalRooms;
    @Column(name = "booked_rooms", nullable = false) private int bookedRooms;
    @Version private long version;
    protected NightlyInventory() {}
    public NightlyInventory(RoomType roomType, LocalDate night, LocalTime checkInTime, int totalRooms) {
        this.roomType = roomType; this.night = night; this.checkInTime = checkInTime; this.totalRooms = totalRooms; this.bookedRooms = 0;
    }
    public Long getId() { return id; }
    public RoomType getRoomType() { return roomType; }
    public LocalDate getNight() { return night; }
    public LocalTime getCheckInTime() { return checkInTime; }
    public int getTotalRooms() { return totalRooms; }
    public int getBookedRooms() { return bookedRooms; }
    public int getRemainingRooms() { return totalRooms - bookedRooms; }
}
