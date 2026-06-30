package com.turfbooking.repository;

import com.turfbooking.entity.Turf;
import com.turfbooking.entity.enums.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TurfRepository extends JpaRepository<Turf, Long> {

    List<Turf> findByIsActiveTrue();

    List<Turf> findBySport(Sport sport);

    List<Turf> findByLocationContainingIgnoreCase(String location);

    boolean existsByNameAndLocation(String name, String location);
}
