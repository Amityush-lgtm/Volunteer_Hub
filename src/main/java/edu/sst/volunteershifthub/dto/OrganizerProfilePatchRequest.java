package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PATCH /api/profiles/{id}. Only supplied fields change.
 * <p>
 * Null handling: a field that is missing or explicitly null is left unchanged.
 * To clear the mission, send "" (stored as null). To clear causes, send [].
 * organizationName and contactEmail cannot be cleared: if supplied they must not be blank.
 */
public record OrganizerProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 200) String organizationName,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Email @Size(max = 254) String contactEmail,
        @Size(max = 2000) String mission,
        List<@NotBlank @Size(max = 100) String> causes
) {
}
