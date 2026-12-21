package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    List<VolunteerShift> findByOrganizerIdOrderByIdAsc(Long organizerId);
}
