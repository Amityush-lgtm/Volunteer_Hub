package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PATCH /api/listings/{id}. Only supplied fields change.
 * <p>
 * Null handling: a field that is missing or explicitly null is left unchanged.
 * To clear causeTags, send []. title and description cannot be cleared: if supplied they must not be blank.
 * A supplied ownerId must refer to an existing profile.
 */
public record VolunteerShiftPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 200) String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 4000) String description,
        List<@NotBlank @Size(max = 100) String> causeTags,
        @Positive Long ownerId
) {
}
