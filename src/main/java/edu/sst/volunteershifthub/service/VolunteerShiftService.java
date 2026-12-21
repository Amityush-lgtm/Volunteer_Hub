package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.ResourceNotFoundException;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileService organizerService;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository, OrganizerProfileService organizerService) {
        this.shiftRepository = shiftRepository;
        this.organizerService = organizerService;
    }

    public VolunteerShiftResponse create(VolunteerShiftRequest request) {
        OrganizerProfile organizer = organizerService.getEntity(request.organizerId());
        VolunteerShift shift = new VolunteerShift(
                request.title().trim(), request.description(), request.causeTags());
        organizer.addShift(shift);
        return VolunteerShiftResponse.from(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream()
                .map(VolunteerShiftResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOrganizer(Long organizerId) {
        organizerService.getEntity(organizerId); // 404 if the organizer does not exist
        return shiftRepository.findByOrganizerIdOrderByIdAsc(organizerId).stream()
                .map(VolunteerShiftResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return VolunteerShiftResponse.from(getEntity(id));
    }

    public VolunteerShiftResponse update(Long id, VolunteerShiftRequest request) {
        VolunteerShift shift = getEntity(id);
        if (!shift.getOrganizer().getId().equals(request.organizerId())) {
            shift.moveTo(organizerService.getEntity(request.organizerId()));
        }
        shift.setTitle(request.title().trim());
        shift.setDescription(request.description());
        shift.setCauseTags(request.causeTags());
        return VolunteerShiftResponse.from(shift);
    }

    public void delete(Long id) {
        VolunteerShift shift = getEntity(id);
        shift.getOrganizer().getShifts().remove(shift); // keep the in-memory relationship in sync
        shiftRepository.delete(shift);
    }

    private VolunteerShift getEntity(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Volunteer shift", id));
    }
}
