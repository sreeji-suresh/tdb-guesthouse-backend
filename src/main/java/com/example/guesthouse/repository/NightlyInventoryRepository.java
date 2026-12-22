package com.example.guesthouse.repository;
import com.example.guesthouse.entity.NightlyInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;
public interface NightlyInventoryRepository extends JpaRepository<NightlyInventory, Long> {
    Optional<NightlyInventory> findByRoomTypeIdAndNight(Long roomTypeId, LocalDate night);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from NightlyInventory i where i.roomType.id = :roomTypeId and i.night = :night")
    Optional<NightlyInventory> findForUpdate(@Param("roomTypeId") Long roomTypeId, @Param("night") LocalDate night);
}
