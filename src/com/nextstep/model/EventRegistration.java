package com.nextstep.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * EventRegistration
 *
 * Domain model tracking a student's registration in a company event,
 * schedule/venue metadata, participation status, and whether learned skills
 * were added to the student's profile.
 */
public class EventRegistration {

    private int id;
    private int studentId;
    private String studentRollNumber;
    private String studentName;
    private int eventId;
    private String eventTitle;
    private String companyName;
    private String eventType;
    private String eventDate;
    private String eventTime;
    private String venue;
    private String mode;
    private String speaker;
    private String eventStatus;
    private String status; // REGISTERED, ATTENDED, COMPLETED, CANCELLED
    private boolean skillsClaimed;
    private LocalDateTime registeredAt;
    private List<String> skillsTaught;

    public EventRegistration() {
        this.status = "REGISTERED";
        this.skillsTaught = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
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

    public String getEventStatus() {
        return eventStatus;
    }

    public void setEventStatus(String eventStatus) {
        this.eventStatus = eventStatus;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSkillsClaimed() {
        return skillsClaimed;
    }

    public void setSkillsClaimed(boolean skillsClaimed) {
        this.skillsClaimed = skillsClaimed;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public List<String> getSkillsTaught() {
        return Collections.unmodifiableList(skillsTaught);
    }

    public void setSkillsTaught(List<String> skillsTaught) {
        this.skillsTaught = (skillsTaught != null) ? new ArrayList<>(skillsTaught) : new ArrayList<>();
    }
}
