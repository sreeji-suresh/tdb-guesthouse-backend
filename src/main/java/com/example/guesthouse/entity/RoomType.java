package com.example.guesthouse.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "room_types", uniqueConstraints = @UniqueConstraint(name = "uk_room_type_name", columnNames = "name"))
public class RoomType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 80) private String name;
    @Column(length = 300) private String description;
    protected RoomType() {}
    public RoomType(String name, String description) { this.name = name; this.description = description; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
