package com.example.guesthouse.repository;
import com.example.guesthouse.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> { boolean existsByNameIgnoreCase(String name); }
