package com.nextstep.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * CompanyEvent
 *
 * Domain model representing a company-hosted campus event (workshop, hackathon, seminar, etc.).
 * Unlike Job postings, events have NO eligibility criteria and allow all students to participate
 * and learn new skills.
 */
public class CompanyEvent {

    private int id;
    private int companyId;
    private String companyName;
    private String title;
    private String eventType; // WORKSHOP, HACKATHON, SEMINAR, TECH_TALK, BOOTCAMP
    private String description;
    private String eventDate; // YYYY-MM-DD
    private String eventTime; // e.g. 10:00 AM - 02:00 PM
    private String venue;
    private String mode;      // ON_CAMPUS, ONLINE, HYBRID
    private String speaker;
    private int maxSeats;
    private int registeredCount;
    private String status;    // OPEN, COMPLETED, CANCELLED
    private LocalDateTime createdAt;
    private List<String> skillsTaught;

    public CompanyEvent() {
        this.eventType = "WORKSHOP";
        this.mode = "ON_CAMPUS";
        this.maxSeats = 100;
        this.status = "OPEN";
        this.skillsTaught = new ArrayList<>();
    }

    public CompanyEvent(int companyId, String title, String eventType, String description,
                        String eventDate, String eventTime, String venue, String mode,
                        String speaker, int maxSeats) {
        this();
        this.companyId = companyId;
        this.title = title;
        this.eventType = eventType;
        this.description = description;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.venue = venue;
        this.mode = mode;
        this.speaker = speaker;
        this.maxSeats = maxSeats;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getSpeaker() {
        return speaker;
    }

    public void setSpeaker(String speaker) {
        this.speaker = speaker;
    }

    public int getMaxSeats() {
        return maxSeats;
    }

    public void setMaxSeats(int maxSeats) {
        this.maxSeats = maxSeats;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getSkillsTaught() {
        return Collections.unmodifiableList(skillsTaught);
    }

    public void setSkillsTaught(List<String> skillsTaught) {
        this.skillsTaught = (skillsTaught != null) ? new ArrayList<>(skillsTaught) : new ArrayList<>();
    }

    public void addSkillTaught(String skill) {
        if (skill != null && !skill.trim().isEmpty() && !this.skillsTaught.contains(skill.trim())) {
            this.skillsTaught.add(skill.trim());
        }
    }

    @Override
    public String toString() {
        return "CompanyEvent{" +
                "id=" + id +
                ", companyName='" + companyName + '\'' +
                ", title='" + title + '\'' +
                ", eventType='" + eventType + '\'' +
                ", eventDate='" + eventDate + '\'' +
                ", venue='" + venue + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
