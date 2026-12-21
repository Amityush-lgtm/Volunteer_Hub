package edu.sst.volunteershifthub.dto;

import edu.sst.volunteershifthub.entity.VolunteerShift;

import java.util.List;

public record VolunteerShiftResponse(
        Long id,
        String title,
        String description,
        List<String> causeTags,
        Long organizerId
) {
    public static VolunteerShiftResponse from(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                List.copyOf(shift.getCauseTags()),
                shift.getOrganizer().getId());
    }
}
