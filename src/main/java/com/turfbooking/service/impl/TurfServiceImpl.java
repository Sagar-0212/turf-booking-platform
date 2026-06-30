package com.turfbooking.service.impl;

import com.turfbooking.dto.request.TurfRequest;
import com.turfbooking.dto.response.TurfResponse;
import com.turfbooking.entity.Turf;
import com.turfbooking.entity.enums.Sport;
import com.turfbooking.exception.BadRequestException;
import com.turfbooking.exception.ResourceNotFoundException;
import com.turfbooking.repository.TurfRepository;
import com.turfbooking.service.TurfService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TurfServiceImpl implements TurfService {

    private final TurfRepository turfRepository;

    @Override
    @Transactional
    public TurfResponse createTurf(TurfRequest request) {
        if (turfRepository.existsByNameAndLocation(request.getName(), request.getLocation())) {
            throw new BadRequestException("Turf with name '" + request.getName() + "' already exists at location '" + request.getLocation() + "'");
        }

        Sport sportEnum;
        try {
            sportEnum = Sport.valueOf(request.getSport().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid sport type: " + request.getSport());
        }

        Turf turf = Turf.builder()
                .name(request.getName())
                .location(request.getLocation())
                .description(request.getDescription())
                .pricePerSlot(request.getPricePerSlot())
                .sport(sportEnum)
                .amenities(request.getAmenities())
                .imageUrl(request.getImageUrl())
                .isActive(true)
                .build();

        Turf savedTurf = turfRepository.save(turf);
        return mapToTurfResponse(savedTurf);
    }

    @Override
    @Transactional(readOnly = true)
    public TurfResponse getTurfById(Long id) {
        Turf turf = turfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turf not found with id: " + id));
        return mapToTurfResponse(turf);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurfResponse> getAllActiveTurfs() {
        return turfRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToTurfResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurfResponse> getTurfsBySport(String sport) {
        try {
            Sport sportEnum = Sport.valueOf(sport.toUpperCase());
            return turfRepository.findBySport(sportEnum)
                    .stream()
                    .map(this::mapToTurfResponse)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid sport type: " + sport);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurfResponse> searchTurfsByLocation(String location) {
        return turfRepository.findByLocationContainingIgnoreCase(location)
                .stream()
                .map(this::mapToTurfResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TurfResponse updateTurf(Long id, TurfRequest request) {
        Turf turf = turfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turf not found with id: " + id));

        if (request.getName() != null) {
            turf.setName(request.getName());
        }
        if (request.getLocation() != null) {
            turf.setLocation(request.getLocation());
        }
        if (request.getDescription() != null) {
            turf.setDescription(request.getDescription());
        }
        if (request.getPricePerSlot() != null) {
            turf.setPricePerSlot(request.getPricePerSlot());
        }
        if (request.getSport() != null) {
            try {
                turf.setSport(Sport.valueOf(request.getSport().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid sport type: " + request.getSport());
            }
        }
        if (request.getAmenities() != null) {
            turf.setAmenities(request.getAmenities());
        }
        if (request.getImageUrl() != null) {
            turf.setImageUrl(request.getImageUrl());
        }

        Turf updatedTurf = turfRepository.save(turf);
        return mapToTurfResponse(updatedTurf);
    }

    @Override
    @Transactional
    public void deleteTurf(Long id) {
        Turf turf = turfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turf not found with id: " + id));
        turf.setIsActive(false); // Soft delete
        turfRepository.save(turf);
    }

    private TurfResponse mapToTurfResponse(Turf turf) {
        return TurfResponse.builder()
                .id(turf.getId())
                .name(turf.getName())
                .location(turf.getLocation())
                .description(turf.getDescription())
                .pricePerSlot(turf.getPricePerSlot())
                .sport(turf.getSport())
                .amenities(turf.getAmenities())
                .imageUrl(turf.getImageUrl())
                .isActive(turf.getIsActive())
                .createdAt(turf.getCreatedAt())
                .build();
    }
}
