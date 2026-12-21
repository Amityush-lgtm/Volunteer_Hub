package edu.sst.volunteershifthub.entity;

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

    /** Stored trimmed and lower-cased, so the unique constraint is effectively case-insensitive. */
    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;

    @Column(length = 2000)
    private String mission;

    /** The causes this organizer works on; these are the profile's searchable tags. */
    @ElementCollection
    @CollectionTable(name = "organizer_causes", joinColumns = @JoinColumn(name = "organizer_id"))
    @Column(name = "cause", nullable = false, length = 100)
    private List<String> causes = new ArrayList<>();

    /** One profile owns many shift listings (the owning side is VolunteerShift.owner). */
    @OneToMany(mappedBy = "owner")
    private List<VolunteerShift> listings = new ArrayList<>();

    protected OrganizerProfile() {
        // for JPA
    }

    public OrganizerProfile(String organizationName, String contactEmail, String mission, List<String> causes) {
        this.organizationName = organizationName;
        this.contactEmail = contactEmail;
        this.mission = mission;
        setCauses(causes);
    }

    /** Adds a listing to this profile and points the listing at it, keeping both sides in sync. */
    public void addListing(VolunteerShift listing) {
        listings.add(listing);
        listing.setOwner(this);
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

    public List<VolunteerShift> getListings() {
        return listings;
    }
}
