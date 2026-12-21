package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "organizer_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_organizer_contact_email", columnNames = "contact_email"))
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_name", nullable = false, length = 200)
    private String organizationName;

    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;

    @Column(length = 2000)
    private String mission;

    @ElementCollection
    @CollectionTable(name = "organizer_causes", joinColumns = @JoinColumn(name = "organizer_id"))
    @Column(name = "cause", nullable = false, length = 100)
    private List<String> causes = new ArrayList<>();

    /** One profile owns many shift listings; deleting a profile removes its listings. */
    @OneToMany(mappedBy = "organizer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VolunteerShift> shifts = new ArrayList<>();

    protected OrganizerProfile() {
        // for JPA
    }

    public OrganizerProfile(String organizationName, String contactEmail, String mission, List<String> causes) {
        this.organizationName = organizationName;
        this.contactEmail = contactEmail;
        this.mission = mission;
        setCauses(causes);
    }

    public void addShift(VolunteerShift shift) {
        shifts.add(shift);
        shift.setOrganizer(this);
    }

    public Long getId() {
        return id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes.clear();
        if (causes != null) {
            this.causes.addAll(causes);
        }
    }

    public List<VolunteerShift> getShifts() {
        return shifts;
    }
}
