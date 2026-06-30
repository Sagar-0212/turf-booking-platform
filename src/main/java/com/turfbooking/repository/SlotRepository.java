package com.turfbooking.repository;

import com.turfbooking.entity.Slot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByTurfIdAndDate(Long turfId, LocalDate date);

    List<Slot> findByTurfIdAndDateAndIsBookedFalse(Long turfId, LocalDate date);

    boolean existsByTurfIdAndDateAndStartTime(Long turfId, LocalDate date, LocalTime startTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findWithLockById(@Param("id") Long id);
}
