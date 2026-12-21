package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body of POST /api/listings. ownerId must be the ID of an existing organizer profile. */
public record VolunteerShiftCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String description,
        List<@NotBlank @Size(max = 100) String> causeTags,
        @NotNull @Positive Long ownerId
) {
}
