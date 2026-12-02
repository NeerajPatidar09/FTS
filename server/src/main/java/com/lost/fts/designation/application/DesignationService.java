package com.lost.fts.designation.application;

import com.lost.fts.designation.api.request.DesignationCreateRequest;
import com.lost.fts.designation.api.response.DesignationResponse;
import java.util.List;

public interface DesignationService {

    DesignationResponse create(DesignationCreateRequest request);
    DesignationResponse update(Long id, DesignationCreateRequest request);
    DesignationResponse getById(Long id);
    List<DesignationResponse> getAll();
    void deactivate(Long id);
}