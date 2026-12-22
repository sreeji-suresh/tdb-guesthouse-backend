package com.example.guesthouse;

import com.example.guesthouse.dto.AvailabilityResponse;
import com.example.guesthouse.dto.BookingResponse;
import com.example.guesthouse.dto.CreateBookingRequest;
import com.example.guesthouse.dto.CreateNightInventoryRequest;
import com.example.guesthouse.dto.CreateRoomTypeRequest;
import com.example.guesthouse.dto.RoomTypeResponse;
import com.example.guesthouse.exception.ApiException;
import com.example.guesthouse.service.GuesthouseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class GuesthouseBookingIntegrationTest {

    @Autowired
    private GuesthouseService service;

    private TestInventory createInventory(int roomCount) {
        String uniqueName = "Standard-" + UUID.randomUUID();
        RoomTypeResponse type = service.createRoomType(
                new CreateRoomTypeRequest(uniqueName, "Standard guest room"));
        LocalDate night = LocalDate.now().plusDays(1);
        service.createInventory(new CreateNightInventoryRequest(
                type.id(), night, LocalTime.of(12, 0), roomCount));
        return new TestInventory(type.id(), night);
    }

    @Test
    void bookingTwoRoomsFromEightLeavesSixRemaining() {
        TestInventory testInventory = createInventory(8);

        BookingResponse booking = service.createBooking(new CreateBookingRequest(
                testInventory.roomTypeId(), testInventory.night(),
                "Anand", "+919876543210", 2));

        AvailabilityResponse availability = service.getAvailability(
                testInventory.roomTypeId(), testInventory.night());

        assertEquals(2, booking.numberOfRooms());
        assertEquals(6, availability.remainingRooms());
        assertEquals(2, availability.bookedRooms());
    }

    @Test
    void bookingMoreRoomsThanRemainingIsRejectedAndAvailabilityIsUnchanged() {
        TestInventory testInventory = createInventory(8);
        service.createBooking(new CreateBookingRequest(testInventory.roomTypeId(),
                testInventory.night(), "Anand", "+919876543210", 2));

        ApiException error = org.junit.jupiter.api.Assertions.assertThrows(ApiException.class,
                () -> service.createBooking(new CreateBookingRequest(testInventory.roomTypeId(),
                        testInventory.night(), "Balan", "+919876543211", 7)));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(6, service.getAvailability(
                testInventory.roomTypeId(), testInventory.night()).remainingRooms());
    }

    @Test
    void fiftySimultaneousRequestsForTenRoomsProduceTenBookingsAndFortyRejections() throws Exception {
        TestInventory testInventory = createInventory(10);
        int requestCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(requestCount);
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                final int requestNumber = i;
                results.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(30, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting to start concurrent booking requests");
                    }
                    try {
                        service.createBooking(new CreateBookingRequest(
                                testInventory.roomTypeId(), testInventory.night(),
                                "Devotee-" + requestNumber, "+919876543210", 1));
                        return true;
                    } catch (ApiException ex) {
                        if (ex.getStatus() == HttpStatus.CONFLICT) {
                            return false;
                        }
                        throw ex;
                    }
                }));
            }

            assertTrue(ready.await(30, TimeUnit.SECONDS), "All booking requests should be ready");
            start.countDown();

            int accepted = 0;
            int rejected = 0;
            for (Future<Boolean> result : results) {
                if (result.get(60, TimeUnit.SECONDS)) {
                    accepted++;
                } else {
                    rejected++;
                }
            }

            assertEquals(10, accepted, "Exactly ten requests should book the ten available rooms");
            assertEquals(40, rejected, "The remaining forty requests should be rejected");

            AvailabilityResponse finalAvailability = service.getAvailability(
                    testInventory.roomTypeId(), testInventory.night());
            assertEquals(10, finalAvailability.totalRooms());
            assertEquals(10, finalAvailability.bookedRooms());
            assertEquals(0, finalAvailability.remainingRooms());
            assertFalse(finalAvailability.remainingRooms() < 0, "Inventory must never become negative");
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Booking worker threads should stop");
        }
    }

    private record TestInventory(Long roomTypeId, LocalDate night) { }
}
