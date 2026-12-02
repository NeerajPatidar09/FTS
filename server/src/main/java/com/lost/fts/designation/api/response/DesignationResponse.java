package com.lost.fts.designation.api.response;

public record DesignationResponse(

    Long id,
    String designationCode,
    String designationName,
    boolean active

) {
}