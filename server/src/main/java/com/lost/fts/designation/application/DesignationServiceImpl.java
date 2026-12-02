package com.lost.fts.designation.application;

import com.lost.fts.designation.api.request.DesignationCreateRequest;
import com.lost.fts.designation.api.response.DesignationResponse;
import com.lost.fts.designation.infrastructure.persistence.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DesignationServiceImpl implements DesignationService {

        private final DesignationRepository repository;

        public DesignationServiceImpl(DesignationRepository repository) {
                this.repository = repository;
        }

        @Override
        public DesignationResponse create(DesignationCreateRequest request) {

                if (repository.existsByDesignationCodeIgnoreCase(
                                request.designationCode())) {
                        throw new IllegalArgumentException(
                                        "Designation code already exists");
                }

                if (repository.existsByDesignationNameIgnoreCase(
                                request.designationName())) {
                        throw new IllegalArgumentException(
                                        "Designation name already exists");
                }

                Designation designation = new Designation();

                designation.setDesignationCode(
                                request.designationCode().trim());

                designation.setDesignationName(
                                request.designationName().trim());

                designation.setActive(true);

                return mapToResponse(repository.save(designation));
        }

        @Override
        public DesignationResponse update(
                        Long id,
                        DesignationCreateRequest request) {

                Designation designation = repository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Designation not found"));

                if (!designation.getDesignationCode().equalsIgnoreCase(
                                request.designationCode())
                                && repository.existsByDesignationCodeIgnoreCase(
                                                request.designationCode())) {
                        throw new IllegalArgumentException(
                                        "Designation code already exists");
                }

                if (!designation.getDesignationName().equalsIgnoreCase(
                                request.designationName())
                                && repository.existsByDesignationNameIgnoreCase(
                                                request.designationName())) {
                        throw new IllegalArgumentException(
                                        "Designation name already exists");
                }

                designation.setDesignationCode(
                                request.designationCode().trim());

                designation.setDesignationName(
                                request.designationName().trim());

                return mapToResponse(repository.save(designation));
        }

        @Override
        @Transactional(readOnly = true)
        public DesignationResponse getById(Long id) {

                return repository.findById(id)
                                .map(this::mapToResponse)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Designation not found"));
        }

        @Override
        @Transactional(readOnly = true)
        public List<DesignationResponse> getAll() {

                return repository.findAll()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        @Override
        public void deactivate(Long id) {

                Designation designation = repository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Designation not found"));

                designation.setActive(false);
                repository.save(designation);
        }

        private DesignationResponse mapToResponse(
                        Designation designation) {

                return new DesignationResponse(
                                designation.getId(),
                                designation.getDesignationCode(),
                                designation.getDesignationName(),
                                designation.isActive());
        }
}