package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PUT /api/listings/{id}: the full editable state.
 * causeTags is required; send [] to clear all tags. A different ownerId moves the listing to that profile.
 */
public record VolunteerShiftReplaceRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull List<@NotBlank @Size(max = 100) String> causeTags,
        @NotNull @Positive Long ownerId
) {
}
