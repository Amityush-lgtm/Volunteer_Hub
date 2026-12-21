package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateResourceException;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class OrganizerProfileService {

    private final OrganizerProfileRepository organizerRepository;

    public OrganizerProfileService(OrganizerProfileRepository organizerRepository) {
        this.organizerRepository = organizerRepository;
    }

    public OrganizerProfileResponse create(OrganizerProfileRequest request) {
        String email = normalizeEmail(request.contactEmail());
        if (organizerRepository.existsByContactEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An organizer with contact email " + email + " already exists");
        }
        OrganizerProfile profile = new OrganizerProfile(
                request.organizationName().trim(), email, request.mission(), request.causes());
        return OrganizerProfileResponse.from(organizerRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return organizerRepository.findAll().stream()
                .map(OrganizerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return OrganizerProfileResponse.from(getEntity(id));
    }

    public OrganizerProfileResponse update(Long id, OrganizerProfileRequest request) {
        OrganizerProfile profile = getEntity(id);
        String email = normalizeEmail(request.contactEmail());
        if (organizerRepository.existsByContactEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("An organizer with contact email " + email + " already exists");
        }
        profile.setOrganizationName(request.organizationName().trim());
        profile.setContactEmail(email);
        profile.setMission(request.mission());
        profile.setCauses(request.causes());
        return OrganizerProfileResponse.from(profile);
    }

    public void delete(Long id) {
        organizerRepository.delete(getEntity(id));
    }

    /** Used by other services that need the managed entity, e.g. to attach a shift. */
    @Transactional(readOnly = true)
    public OrganizerProfile getEntity(Long id) {
        return organizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer profile", id));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
