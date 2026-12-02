package com.lost.fts.designation.api;

import com.lost.fts.designation.api.request.DesignationCreateRequest;
import com.lost.fts.designation.api.response.DesignationResponse;
import com.lost.fts.designation.application.DesignationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/designations")
public class DesignationController {

    private final DesignationService service;

    public DesignationController(DesignationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DesignationResponse create(@Valid @RequestBody DesignationCreateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DesignationResponse update(@PathVariable Long id, @Valid @RequestBody DesignationCreateRequest request) {
        return service.update(id, request);
    }

    @GetMapping
    public List<DesignationResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DesignationResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        service.deactivate(id);
    }
}