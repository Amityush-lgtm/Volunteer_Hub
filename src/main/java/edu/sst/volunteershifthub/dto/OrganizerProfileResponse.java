package edu.sst.volunteershifthub.dto;

import edu.sst.volunteershifthub.entity.OrganizerProfile;

import java.util.List;

public record OrganizerProfileResponse(
        Long id,
        String organizationName,
        String contactEmail,
        String mission,
        List<String> causes
) {
    public static OrganizerProfileResponse from(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                List.copyOf(profile.getCauses()));
    }
}
