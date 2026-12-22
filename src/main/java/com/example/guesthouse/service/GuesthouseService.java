package com.example.guesthouse.service;

import com.example.guesthouse.dto.*;
import com.example.guesthouse.entity.*;
import com.example.guesthouse.exception.ApiException;
import com.example.guesthouse.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class GuesthouseService {
    private final RoomTypeRepository roomTypes;
    private final NightlyInventoryRepository inventories;
    private final BookingRepository bookings;
    public GuesthouseService(RoomTypeRepository roomTypes, NightlyInventoryRepository inventories, BookingRepository bookings) {
        this.roomTypes = roomTypes; this.inventories = inventories; this.bookings = bookings;
    }
    @Transactional
    public RoomTypeResponse createRoomType(CreateRoomTypeRequest request) {
        if (roomTypes.existsByNameIgnoreCase(request.name().trim())) throw new ApiException(HttpStatus.CONFLICT, "Room type already exists: " + request.name());
        RoomType saved = roomTypes.save(new RoomType(request.name().trim(), request.description()));
        return new RoomTypeResponse(saved.getId(), saved.getName(), saved.getDescription());
    }
    @Transactional(readOnly = true)
    public List<RoomTypeResponse> getRoomTypes() {
        return roomTypes.findAll().stream().map(r -> new RoomTypeResponse(r.getId(), r.getName(), r.getDescription())).toList();
    }
    @Transactional
    public AvailabilityResponse createInventory(CreateNightInventoryRequest request) {
        RoomType roomType = roomTypes.findById(request.roomTypeId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room type not found: " + request.roomTypeId()));
        if (inventories.findByRoomTypeIdAndNight(roomType.getId(), request.night()).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "Inventory already exists for this room type and night");
        NightlyInventory saved = inventories.save(new NightlyInventory(roomType, request.night(), request.checkInTime(), request.totalRooms()));
        return availability(saved);
    }
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability(Long roomTypeId, LocalDate night) {
        NightlyInventory inventory = inventories.findByRoomTypeIdAndNight(roomTypeId, night)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No room inventory found for room type " + roomTypeId + " on " + night));
        return availability(inventory);
    }
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        // Read the inventory identity first. The actual reservation is performed
        // by one conditional UPDATE, so concurrent app instances cannot both
        // reserve the same remaining rooms.
        NightlyInventory inventory = inventories.findByRoomTypeIdAndNight(request.roomTypeId(), request.night())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No room inventory found for room type " + request.roomTypeId() + " on " + request.night()));

        int updatedRows = inventories.reserveRoomsAtomically(inventory.getId(), request.numberOfRooms());
        if (updatedRows == 0) {
            // The conditional update did not reserve anything. Reload to report
            // the latest remaining count rather than the stale pre-update value.
            NightlyInventory current = inventories.findById(inventory.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room inventory no longer exists"));
            throw new ApiException(HttpStatus.CONFLICT,
                    "Only " + current.getRemainingRooms() + " room(s) remain for this room type and night");
        }

        // The modifying query clears the persistence context; reload the row so
        // the response and booking reference use the committed reservation state.
        NightlyInventory reservedInventory = inventories.findById(inventory.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room inventory no longer exists"));

        Booking booking = bookings.save(new Booking(reservedInventory, request.devoteeName().trim(),
                request.phoneNumber(), request.numberOfRooms()));
        return new BookingResponse(booking.getId(), reservedInventory.getRoomType().getId(),
                reservedInventory.getRoomType().getName(), reservedInventory.getNight(),
                booking.getDevoteeName(), booking.getPhoneNumber(), booking.getNumberOfRooms(),
                reservedInventory.getRemainingRooms(), booking.getBookedAt());
    }
    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
        Booking booking = bookings.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
        NightlyInventory inventory = booking.getInventory();
        return new BookingResponse(booking.getId(), inventory.getRoomType().getId(), inventory.getRoomType().getName(), inventory.getNight(), booking.getDevoteeName(), booking.getPhoneNumber(), booking.getNumberOfRooms(), inventory.getRemainingRooms(), booking.getBookedAt());
    }
    private AvailabilityResponse availability(NightlyInventory i) {
        return new AvailabilityResponse(i.getRoomType().getId(), i.getRoomType().getName(), i.getNight(), i.getCheckInTime(), i.getTotalRooms(), i.getBookedRooms(), i.getRemainingRooms());
    }
}
