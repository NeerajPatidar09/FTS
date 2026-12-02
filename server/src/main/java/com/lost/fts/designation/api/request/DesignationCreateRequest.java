package com.lost.fts.designation.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DesignationCreateRequest(
    @NotBlank @Size(max = 30) String designationCode,
    @NotBlank @Size(max = 100) String designationName
) {}