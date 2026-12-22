package com.example.guesthouse.repository;

import com.example.guesthouse.entity.NightlyInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface NightlyInventoryRepository extends JpaRepository<NightlyInventory, Long> {

    Optional<NightlyInventory> findByRoomTypeIdAndNight(Long roomTypeId, LocalDate night);

    /**
     * Atomically reserves rooms only when the requested quantity still fits.
     * The database serializes concurrent updates to this inventory row. This is
     * safe across application instances that connect to the same database.
     *
     * Incrementing the version column keeps the JPA @Version value in sync
     * because this is a bulk/native update and bypasses normal entity tracking.
     *
     * @return 1 when the reservation succeeds, otherwise 0.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE nightly_inventory
               SET booked_rooms = booked_rooms + :requestedRooms,
                   version = version + 1
             WHERE id = :inventoryId
               AND booked_rooms + :requestedRooms <= total_rooms
            """, nativeQuery = true)
    int reserveRoomsAtomically(@Param("inventoryId") Long inventoryId,
                               @Param("requestedRooms") int requestedRooms);
}
