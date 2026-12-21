package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /** Assignment and meeting details (where to meet, who to ask for, what to bring). */
    @Column(nullable = false, length = 4000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "shift_cause_tags", joinColumns = @JoinColumn(name = "shift_id"))
    @Column(name = "cause_tag", nullable = false, length = 100)
    private List<String> causeTags = new ArrayList<>();

    /** Every listing must belong to an existing organizer profile. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private OrganizerProfile organizer;

    protected VolunteerShift() {
        // for JPA
    }

    public VolunteerShift(String title, String description, List<String> causeTags) {
        this.title = title;
        this.description = description;
        setCauseTags(causeTags);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags.clear();
        if (causeTags != null) {
            this.causeTags.addAll(causeTags);
        }
    }

    public OrganizerProfile getOrganizer() {
        return organizer;
    }

    void setOrganizer(OrganizerProfile organizer) {
        this.organizer = organizer;
    }

    /** Moves this listing to another organizer, keeping both sides of the relationship in sync. */
    public void moveTo(OrganizerProfile newOrganizer) {
        if (organizer != null) {
            organizer.getShifts().remove(this);
        }
        newOrganizer.addShift(this);
    }
}
