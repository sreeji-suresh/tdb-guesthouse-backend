package com.example.guesthouse;

import com.example.guesthouse.dto.*;
import com.example.guesthouse.exception.ApiException;
import com.example.guesthouse.service.GuesthouseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class GuesthouseBookingIntegrationTest {
    @Autowired GuesthouseService service;

    private Long createStandardInventory() {
        RoomTypeResponse type = service.createRoomType(new CreateRoomTypeRequest("Standard", "Standard guest room"));
        service.createInventory(new CreateNightInventoryRequest(type.id(), LocalDate.now().plusDays(1), LocalTime.of(12, 0), 8));
        return type.id();
    }

    @Test
    void bookingTwoRoomsFromEightLeavesSixRemaining() {
        Long roomTypeId = createStandardInventory();
        LocalDate night = LocalDate.now().plusDays(1);
        BookingResponse booking = service.createBooking(new CreateBookingRequest(roomTypeId, night, "Anand", "+919876543210", 2));
        AvailabilityResponse availability = service.getAvailability(roomTypeId, night);
        assertEquals(2, booking.numberOfRooms());
        assertEquals(6, availability.remainingRooms());
        assertEquals(2, availability.bookedRooms());
    }

    @Test
    void bookingMoreRoomsThanRemainingIsRejectedAndAvailabilityIsUnchanged() {
        Long roomTypeId = createStandardInventory();
        LocalDate night = LocalDate.now().plusDays(1);
        service.createBooking(new CreateBookingRequest(roomTypeId, night, "Anand", "+919876543210", 2));
        ApiException error = assertThrows(ApiException.class, () ->
                service.createBooking(new CreateBookingRequest(roomTypeId, night, "Balan", "+919876543211", 7)));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(6, service.getAvailability(roomTypeId, night).remainingRooms());
    }
}
