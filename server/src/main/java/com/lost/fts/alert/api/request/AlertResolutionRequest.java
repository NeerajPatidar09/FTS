
package com.lost.fts.alert.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlertResolutionRequest(
        @NotBlank
        @Size(max = 100)
        String resolutionCode
) {
}
