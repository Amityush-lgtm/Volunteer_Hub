package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body of POST /api/profiles. The ID is generated, so it is not accepted here. */
public record OrganizerProfileCreateRequest(
        @NotBlank @Size(max = 200) String organizationName,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @Size(max = 2000) String mission,
        List<@NotBlank @Size(max = 100) String> causes
) {
}
