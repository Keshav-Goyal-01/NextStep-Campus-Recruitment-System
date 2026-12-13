package com.nextstep.service;

import com.nextstep.dao.CompanyDAO;
import com.nextstep.dao.EventDAO;
import com.nextstep.dao.StudentDAO;
import com.nextstep.database.DatabaseConnection;
import com.nextstep.model.CompanyEvent;
import com.nextstep.model.EventRegistration;
import com.nextstep.model.Role;
import com.nextstep.model.Student;
import com.nextstep.model.User;
import com.nextstep.util.ValidationUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * EventService
 *
 * Manages company-hosted learning events, workshops, and hackathons.
 * Completely separate from job drives:
 * - Placement Officers post and manage company events and track participants.
 * - Students can apply to any open event WITHOUT academic/eligibility restrictions,
 *   track date/venue/schedule details, and add learned skills directly to their profile.
 */
public class EventService {

    private final EventDAO eventDAO;
    private final CompanyDAO companyDAO;
    private final StudentDAO studentDAO;

    public EventService() {
        this(new EventDAO(), new CompanyDAO(), new StudentDAO());
    }

    public EventService(EventDAO eventDAO, CompanyDAO companyDAO, StudentDAO studentDAO) {
        this.eventDAO = eventDAO;
        this.companyDAO = companyDAO;
        this.studentDAO = studentDAO;
    }

    public static class SkillClaimResult {
        private final List<String> newlyAddedSkills;
        private final List<String> alreadyKnownSkills;

        public SkillClaimResult(List<String> newlyAddedSkills, List<String> alreadyKnownSkills) {
            this.newlyAddedSkills = newlyAddedSkills != null ? newlyAddedSkills : Collections.emptyList();
            this.alreadyKnownSkills = alreadyKnownSkills != null ? alreadyKnownSkills : Collections.emptyList();
        }

        public List<String> getNewlyAddedSkills() {
            return Collections.unmodifiableList(newlyAddedSkills);
        }

        public List<String> getAlreadyKnownSkills() {
            return Collections.unmodifiableList(alreadyKnownSkills);
        }
    }

    public List<CompanyEvent> getAllEvents() throws SQLException {
        return eventDAO.findAllEvents();
    }

    public List<CompanyEvent> getOpenEvents() throws SQLException {
        return eventDAO.findOpenEvents();
    }

    public CompanyEvent getEventById(int eventId) throws SQLException {
        return eventDAO.findById(eventId);
    }

    public CompanyEvent postEvent(User officer, CompanyEvent event, List<String> skillsTaught) throws SQLException {
        requireOfficer(officer);
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        if (companyDAO.findById(event.getCompanyId()) == null) {
            throw new IllegalArgumentException("Selected company does not exist.");
        }
        if (ValidationUtil.isNullOrBlank(event.getTitle())) {
            throw new IllegalArgumentException("Event title cannot be empty.");
        }
        if (ValidationUtil.isNullOrBlank(event.getEventDate())) {
            throw new IllegalArgumentException("Event date cannot be empty.");
        }
        if (ValidationUtil.isNullOrBlank(event.getEventTime())) {
            throw new IllegalArgumentException("Event time cannot be empty.");
        }
        if (ValidationUtil.isNullOrBlank(event.getVenue())) {
            throw new IllegalArgumentException("Event venue cannot be empty.");
        }
        if (event.getMaxSeats() <= 0) {
            throw new IllegalArgumentException("Max seats must be greater than zero.");
        }
        return eventDAO.createEvent(event, skillsTaught);
    }

    public boolean updateEvent(User officer, CompanyEvent event, List<String> skillsTaught) throws SQLException {
        requireOfficer(officer);
        if (event == null || event.getId() <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }
        return eventDAO.updateEvent(event, skillsTaught);
    }

    public boolean updateEventStatus(User officer, int eventId, String newStatus) throws SQLException {
        requireOfficer(officer);
        if (ValidationUtil.isNullOrBlank(newStatus)) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        String normalized = newStatus.trim().toUpperCase();
        if (!"OPEN".equals(normalized) && !"COMPLETED".equals(normalized) && !"CANCELLED".equals(normalized)) {
            throw new IllegalArgumentException("Invalid event status. Use OPEN, COMPLETED, or CANCELLED.");
        }
        return eventDAO.updateEventStatus(eventId, normalized);
    }

    public List<EventRegistration> getEventParticipants(User officer, int eventId) throws SQLException {
        requireOfficer(officer);
        return eventDAO.findRegistrationsByEvent(eventId);
    }

    public boolean updateParticipantStatus(User officer, int registrationId, String newStatus) throws SQLException {
        requireOfficer(officer);
        if (ValidationUtil.isNullOrBlank(newStatus)) {
            throw new IllegalArgumentException("Participant status cannot be empty.");
        }
        String normalized = newStatus.trim().toUpperCase();
        if (!"REGISTERED".equals(normalized) && !"ATTENDED".equals(normalized)
                && !"COMPLETED".equals(normalized) && !"CANCELLED".equals(normalized)) {
            throw new IllegalArgumentException("Invalid status. Use REGISTERED, ATTENDED, COMPLETED, or CANCELLED.");
        }
        return eventDAO.updateRegistrationStatus(registrationId, normalized);
    }

    /**
     * Registers a student for a company event WITHOUT any academic or skill eligibility checks.
     */
    public EventRegistration applyForEvent(Student student, int eventId) throws SQLException {
        if (student == null || student.getId() <= 0) {
            throw new IllegalArgumentException("Valid student profile is required.");
        }
        CompanyEvent event = eventDAO.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event ID " + eventId + " not found.");
        }
        if (!"OPEN".equalsIgnoreCase(event.getStatus())) {
            throw new IllegalStateException("This event is currently " + event.getStatus() + " and not accepting registrations.");
        }
        if (event.getRegisteredCount() >= event.getMaxSeats()) {
            throw new IllegalStateException("Sorry, all " + event.getMaxSeats() + " seats for this event are full.");
        }
        if (eventDAO.isStudentRegistered(student.getId(), eventId)) {
            throw new IllegalStateException("You are already registered for '" + event.getTitle() + "'.");
        }
        return eventDAO.registerStudent(student.getId(), eventId);
    }

    public List<EventRegistration> getStudentRegistrations(int studentId) throws SQLException {
        return eventDAO.findRegistrationsByStudent(studentId);
    }

    /**
     * Adds the skills taught in the event (plus any extra learned skills entered by the student)
     * directly to the student's profile in MySQL and in memory.
     */
    public SkillClaimResult learnAndAddSkillsFromEvent(Student student, int registrationId, List<String> extraLearnedSkills) throws SQLException {
        if (student == null || student.getId() <= 0) {
            throw new IllegalArgumentException("Valid student profile is required.");
        }
        EventRegistration reg = eventDAO.findRegistrationById(registrationId);
        if (reg == null || reg.getStudentId() != student.getId()) {
            throw new IllegalArgumentException("Event registration record not found for your account.");
        }
        if ("CANCELLED".equalsIgnoreCase(reg.getStatus())) {
            throw new IllegalStateException("Cannot add skills from a cancelled registration.");
        }

        List<String> candidateSkills = new ArrayList<>();
        if (reg.getSkillsTaught() != null) {
            candidateSkills.addAll(reg.getSkillsTaught());
        }
        if (extraLearnedSkills != null) {
            candidateSkills.addAll(extraLearnedSkills);
        }

        List<String> currentSkills = studentDAO.getStudentSkills(student.getId());
        List<String> newlyAdded = new ArrayList<>();
        List<String> alreadyKnown = new ArrayList<>();

        for (String skill : candidateSkills) {
            if (skill == null || skill.trim().isEmpty()) {
                continue;
            }
            String clean = skill.trim();
            boolean exists = false;
            for (String existing : currentSkills) {
                if (existing.equalsIgnoreCase(clean)) {
                    exists = true;
                    break;
                }
            }
            for (String added : newlyAdded) {
                if (added.equalsIgnoreCase(clean)) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                alreadyKnown.add(clean);
            } else {
                newlyAdded.add(clean);
            }
        }

        if (!newlyAdded.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                studentDAO.saveStudentSkills(conn, student.getId(), newlyAdded);
            }
            for (String skill : newlyAdded) {
                student.addSkill(skill);
            }
        }

        eventDAO.markSkillsClaimed(registrationId);
        return new SkillClaimResult(newlyAdded, alreadyKnown);
    }

    private void requireOfficer(User user) {
        if (user == null || user.getRole() != Role.PLACEMENT_OFFICER) {
            throw new SecurityException("Access denied: Placement Officer authorization required.");
        }
    }
}
