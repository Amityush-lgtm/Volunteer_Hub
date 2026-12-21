package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PUT /api/profiles/{id}: the full editable state.
 * A missing or null mission clears it. causes is required; send [] to clear all causes.
 */
public record OrganizerProfileReplaceRequest(
        @NotBlank @Size(max = 200) String organizationName,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @Size(max = 2000) String mission,
        @NotNull List<@NotBlank @Size(max = 100) String> causes
) {
}
