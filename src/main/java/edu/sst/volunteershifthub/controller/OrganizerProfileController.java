package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/organizers")
public class OrganizerProfileController {

    private final OrganizerProfileService organizerService;
    private final VolunteerShiftService shiftService;

    public OrganizerProfileController(OrganizerProfileService organizerService, VolunteerShiftService shiftService) {
        this.organizerService = organizerService;
        this.shiftService = shiftService;
    }

    @PostMapping
    public ResponseEntity<OrganizerProfileResponse> create(@Valid @RequestBody OrganizerProfileRequest request) {
        OrganizerProfileResponse created = organizerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<OrganizerProfileResponse> findAll() {
        return organizerService.findAll();
    }

    @GetMapping("/{id}")
    public OrganizerProfileResponse findById(@PathVariable Long id) {
        return organizerService.findById(id);
    }

    @GetMapping("/{id}/shifts")
    public List<VolunteerShiftResponse> findShifts(@PathVariable Long id) {
        return shiftService.findByOrganizer(id);
    }

    @PutMapping("/{id}")
    public OrganizerProfileResponse update(@PathVariable Long id, @Valid @RequestBody OrganizerProfileRequest request) {
        return organizerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organizerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
