package com.turfbooking.service;

import com.turfbooking.dto.request.TurfRequest;
import com.turfbooking.dto.response.TurfResponse;

import java.util.List;

public interface TurfService {

    TurfResponse createTurf(TurfRequest request);

    TurfResponse getTurfById(Long id);

    List<TurfResponse> getAllActiveTurfs();

    List<TurfResponse> getTurfsBySport(String sport);

    List<TurfResponse> searchTurfsByLocation(String location);

    TurfResponse updateTurf(Long id, TurfRequest request);

    void deleteTurf(Long id);
}
