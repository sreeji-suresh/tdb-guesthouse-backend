package com.example.guesthouse.controller;
import com.example.guesthouse.dto.*;
import com.example.guesthouse.service.GuesthouseService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/api")
public class RoomTypeController {
    private final GuesthouseService service;
    public RoomTypeController(GuesthouseService service) {
        this.service = service; }
    @PostMapping("/room-types")
    public ResponseEntity<RoomTypeResponse> createRoomType(@Valid @RequestBody CreateRoomTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRoomType(request)); }
    @GetMapping("/room-types")
    public List<RoomTypeResponse> getRoomTypes() { return service.getRoomTypes(); }
    @PostMapping("/nightly-inventory")
    public ResponseEntity<AvailabilityResponse> createInventory(@Valid @RequestBody CreateNightInventoryRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createInventory(request)); }
    @GetMapping("/room-types/{roomTypeId}/availability")
    public AvailabilityResponse availability(@PathVariable Long roomTypeId, @RequestParam LocalDate night) { return service.getAvailability(roomTypeId, night); }
}
