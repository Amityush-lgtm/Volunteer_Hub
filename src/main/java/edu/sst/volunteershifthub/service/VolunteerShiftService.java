package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository,
                                 OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = getOwner(request.ownerId());
        VolunteerShift shift = new VolunteerShift(
                request.title().trim(),
                request.description().trim(),
                Tags.normalize(request.causeTags()));
        owner.addListing(shift);
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll(Sort.by("id")).stream()
                .map(VolunteerShiftService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return toResponse(getShift(id));
    }

    /** PUT: every editable field is overwritten; the generated ID is kept. */
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = getShift(id);
        changeOwnerIfNeeded(shift, request.ownerId());
        shift.setTitle(request.title().trim());
        shift.setDescription(request.description().trim());
        shift.setCauseTags(Tags.normalize(request.causeTags()));
        return toResponse(shift);
    }

    /** PATCH: only non-null fields are applied; everything else is preserved. */
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = getShift(id);
        if (request.ownerId() != null) {
            changeOwnerIfNeeded(shift, request.ownerId());
        }
        if (request.title() != null) {
            shift.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            shift.setDescription(request.description().trim());
        }
        if (request.causeTags() != null) {
            shift.setCauseTags(Tags.normalize(request.causeTags()));
        }
        return toResponse(shift);
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        return shiftRepository.findDistinctByTag(tag.trim()).stream()
                .map(VolunteerShiftService::toResponse)
                .toList();
    }

    /** Listings of one profile. Returns 404 for an unknown profile, [] for a profile with no listings. */
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Organizer profile", ownerId);
        }
        return shiftRepository.findByOwner_Id(ownerId).stream()
                .map(VolunteerShiftService::toResponse)
                .toList();
    }

    private void changeOwnerIfNeeded(VolunteerShift shift, Long ownerId) {
        if (!shift.getOwner().getId().equals(ownerId)) {
            shift.moveTo(getOwner(ownerId));
        }
    }

    private VolunteerShift getShift(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Volunteer shift", id));
    }

    private OrganizerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer profile", ownerId));
    }

    private static VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                List.copyOf(shift.getCauseTags()),
                shift.getOwner().getId());
    }
}
