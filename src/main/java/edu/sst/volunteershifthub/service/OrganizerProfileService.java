package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateResourceException;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class OrganizerProfileService {

    private final OrganizerProfileRepository profileRepository;

    public OrganizerProfileService(OrganizerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String email = normalizeEmail(request.contactEmail());
        ensureEmailAvailable(email, null);
        OrganizerProfile profile = new OrganizerProfile(
                request.organizationName().trim(),
                email,
                blankToNull(request.mission()),
                Tags.normalize(request.causes()));
        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return profileRepository.findAll(Sort.by("id")).stream()
                .map(OrganizerProfileService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    /** PUT: every editable field is overwritten; the generated ID is kept. */
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = getProfile(id);
        String email = normalizeEmail(request.contactEmail());
        ensureEmailAvailable(email, id);
        profile.setOrganizationName(request.organizationName().trim());
        profile.setContactEmail(email);
        profile.setMission(blankToNull(request.mission()));
        profile.setCauses(Tags.normalize(request.causes()));
        return toResponse(profile);
    }

    /** PATCH: only non-null fields are applied; everything else is preserved. */
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = getProfile(id);
        if (request.organizationName() != null) {
            profile.setOrganizationName(request.organizationName().trim());
        }
        if (request.contactEmail() != null) {
            String email = normalizeEmail(request.contactEmail());
            ensureEmailAvailable(email, id);
            profile.setContactEmail(email);
        }
        if (request.mission() != null) {
            profile.setMission(blankToNull(request.mission()));
        }
        if (request.causes() != null) {
            profile.setCauses(Tags.normalize(request.causes()));
        }
        return toResponse(profile);
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        return profileRepository.findDistinctByTag(tag.trim()).stream()
                .map(OrganizerProfileService::toResponse)
                .toList();
    }

    private OrganizerProfile getProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer profile", id));
    }

    /** Throws 409 if another profile (not the one with currentId) already uses this email. */
    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Contact email " + email + " is already in use");
                });
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                List.copyOf(profile.getCauses()));
    }
}
