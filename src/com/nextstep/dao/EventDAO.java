package com.nextstep.dao;

import com.nextstep.database.DatabaseConnection;
import com.nextstep.model.CompanyEvent;
import com.nextstep.model.EventRegistration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * EventDAO
 *
 * Handles persistence for company events, skills taught in events,
 * and student event registrations (completely separate from job drives).
 */
public class EventDAO {

    private static volatile boolean schemaInitialized = false;

    public void ensureTablesExist(Connection conn) throws SQLException {
        if (schemaInitialized) {
            return;
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS events (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "company_id INT NOT NULL," +
                    "title VARCHAR(120) NOT NULL," +
                    "event_type VARCHAR(50) NOT NULL DEFAULT 'WORKSHOP'," +
                    "description TEXT NOT NULL," +
                    "event_date VARCHAR(30) NOT NULL," +
                    "event_time VARCHAR(40) NOT NULL," +
                    "venue VARCHAR(120) NOT NULL," +
                    "mode VARCHAR(30) NOT NULL DEFAULT 'ON_CAMPUS'," +
                    "speaker VARCHAR(100) NOT NULL," +
                    "max_seats INT NOT NULL DEFAULT 100," +
                    "status ENUM('OPEN', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'OPEN'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE RESTRICT," +
                    "INDEX idx_events_company (company_id)," +
                    "INDEX idx_events_status (status)" +
                    ") ENGINE=InnoDB"
            );
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS event_skills (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "event_id INT NOT NULL," +
                    "skill_name VARCHAR(50) NOT NULL," +
                    "FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE," +
                    "CONSTRAINT uq_event_skill UNIQUE (event_id, skill_name)," +
                    "INDEX idx_event_skills_skill (skill_name)" +
                    ") ENGINE=InnoDB"
            );
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS event_registrations (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "student_id INT NOT NULL," +
                    "event_id INT NOT NULL," +
                    "status ENUM('REGISTERED', 'ATTENDED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'REGISTERED'," +
                    "skills_claimed TINYINT(1) NOT NULL DEFAULT 0," +
                    "registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE," +
                    "CONSTRAINT uq_student_event UNIQUE (student_id, event_id)," +
                    "INDEX idx_event_reg_student (student_id)," +
                    "INDEX idx_event_reg_event (event_id)" +
                    ") ENGINE=InnoDB"
            );
            schemaInitialized = true;
        }
    }

    public CompanyEvent createEvent(CompanyEvent event, List<String> skillsTaught) throws SQLException {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        String sql = "INSERT INTO events (company_id, title, event_type, description, event_date, event_time, venue, mode, speaker, max_seats, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            conn.setAutoCommit(false);
            try {
                int generatedId;
                try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, event.getCompanyId());
                    stmt.setString(2, event.getTitle().trim());
                    stmt.setString(3, event.getEventType() != null ? event.getEventType().trim().toUpperCase() : "WORKSHOP");
                    stmt.setString(4, event.getDescription() != null ? event.getDescription().trim() : "Company learning event");
                    stmt.setString(5, event.getEventDate().trim());
                    stmt.setString(6, event.getEventTime().trim());
                    stmt.setString(7, event.getVenue().trim());
                    stmt.setString(8, event.getMode() != null ? event.getMode().trim().toUpperCase() : "ON_CAMPUS");
                    stmt.setString(9, event.getSpeaker() != null ? event.getSpeaker().trim() : "Industry Mentor");
                    stmt.setInt(10, event.getMaxSeats() > 0 ? event.getMaxSeats() : 100);
                    stmt.setString(11, event.getStatus() != null ? event.getStatus().trim().toUpperCase() : "OPEN");

                    stmt.executeUpdate();
                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            generatedId = keys.getInt(1);
                        } else {
                            throw new SQLException("Creating event failed, no ID obtained.");
                        }
                    }
                }

                saveEventSkills(conn, generatedId, skillsTaught);
                conn.commit();
                event.setId(generatedId);
                event.setSkillsTaught(skillsTaught);
                return event;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateEvent(CompanyEvent event, List<String> skillsTaught) throws SQLException {
        if (event == null || event.getId() <= 0) {
            return false;
        }
        String sql = "UPDATE events SET title = ?, event_type = ?, description = ?, event_date = ?, " +
                     "event_time = ?, venue = ?, mode = ?, speaker = ?, max_seats = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            conn.setAutoCommit(false);
            try {
                boolean updated;
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, event.getTitle().trim());
                    stmt.setString(2, event.getEventType().trim().toUpperCase());
                    stmt.setString(3, event.getDescription().trim());
                    stmt.setString(4, event.getEventDate().trim());
                    stmt.setString(5, event.getEventTime().trim());
                    stmt.setString(6, event.getVenue().trim());
                    stmt.setString(7, event.getMode().trim().toUpperCase());
                    stmt.setString(8, event.getSpeaker().trim());
                    stmt.setInt(9, event.getMaxSeats());
                    stmt.setString(10, event.getStatus().trim().toUpperCase());
                    stmt.setInt(11, event.getId());
                    updated = stmt.executeUpdate() > 0;
                }
                if (skillsTaught != null) {
                    try (PreparedStatement del = conn.prepareStatement("DELETE FROM event_skills WHERE event_id = ?")) {
                        del.setInt(1, event.getId());
                        del.executeUpdate();
                    }
                    saveEventSkills(conn, event.getId(), skillsTaught);
                }
                conn.commit();
                return updated;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateEventStatus(int eventId, String status) throws SQLException {
        String sql = "UPDATE events SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, status.trim().toUpperCase());
                stmt.setInt(2, eventId);
                return stmt.executeUpdate() > 0;
            }
        }
    }

    public List<CompanyEvent> findAllEvents() throws SQLException {
        return queryEvents(false);
    }

    public List<CompanyEvent> findOpenEvents() throws SQLException {
        return queryEvents(true);
    }

    private List<CompanyEvent> queryEvents(boolean openOnly) throws SQLException {
        List<CompanyEvent> events = new ArrayList<>();
        String whereClause = openOnly ? "WHERE e.status = 'OPEN' " : "";
        String sql = "SELECT e.id, e.company_id, c.name AS company_name, e.title, e.event_type, e.description, " +
                     "e.event_date, e.event_time, e.venue, e.mode, e.speaker, e.max_seats, e.status, e.created_at, " +
                     "(SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.id AND r.status <> 'CANCELLED') AS reg_count " +
                     "FROM events e " +
                     "JOIN companies c ON e.company_id = c.id " +
                     whereClause +
                     "ORDER BY e.event_date ASC, e.id DESC";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    events.add(mapRowToEvent(conn, rs));
                }
            }
        }
        return events;
    }

    public CompanyEvent findById(int eventId) throws SQLException {
        String sql = "SELECT e.id, e.company_id, c.name AS company_name, e.title, e.event_type, e.description, " +
                     "e.event_date, e.event_time, e.venue, e.mode, e.speaker, e.max_seats, e.status, e.created_at, " +
                     "(SELECT COUNT(*) FROM event_registrations r WHERE r.event_id = e.id AND r.status <> 'CANCELLED') AS reg_count " +
                     "FROM events e " +
                     "JOIN companies c ON e.company_id = c.id " +
                     "WHERE e.id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, eventId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToEvent(conn, rs);
                    }
                }
            }
        }
        return null;
    }

    public boolean isStudentRegistered(int studentId, int eventId) throws SQLException {
        String sql = "SELECT 1 FROM event_registrations WHERE student_id = ? AND event_id = ? AND status <> 'CANCELLED' LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, eventId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public EventRegistration registerStudent(int studentId, int eventId) throws SQLException {
        String sql = "INSERT INTO event_registrations (student_id, event_id, status, skills_claimed) VALUES (?, ?, 'REGISTERED', 0)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, eventId);
                stmt.executeUpdate();
                int id = 0;
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        id = keys.getInt(1);
                    }
                }
                return findRegistrationById(id);
            }
        }
    }

    public List<EventRegistration> findRegistrationsByStudent(int studentId) throws SQLException {
        String sql = "SELECT r.id, r.student_id, s.student_id AS student_roll, s.full_name AS student_name, " +
                     "r.event_id, e.title AS event_title, c.name AS company_name, e.event_type, " +
                     "e.event_date, e.event_time, e.venue, e.mode, e.speaker, e.status AS event_status, " +
                     "r.status, r.skills_claimed, r.registered_at " +
                     "FROM event_registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN events e ON r.event_id = e.id " +
                     "JOIN companies c ON e.company_id = c.id " +
                     "WHERE r.student_id = ? " +
                     "ORDER BY e.event_date ASC, r.registered_at DESC";

        List<EventRegistration> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, studentId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRowToRegistration(conn, rs));
                    }
                }
            }
        }
        return list;
    }

    public List<EventRegistration> findRegistrationsByEvent(int eventId) throws SQLException {
        String sql = "SELECT r.id, r.student_id, s.student_id AS student_roll, s.full_name AS student_name, " +
                     "r.event_id, e.title AS event_title, c.name AS company_name, e.event_type, " +
                     "e.event_date, e.event_time, e.venue, e.mode, e.speaker, e.status AS event_status, " +
                     "r.status, r.skills_claimed, r.registered_at " +
                     "FROM event_registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN events e ON r.event_id = e.id " +
                     "JOIN companies c ON e.company_id = c.id " +
                     "WHERE r.event_id = ? " +
                     "ORDER BY r.registered_at ASC";

        List<EventRegistration> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, eventId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRowToRegistration(conn, rs));
                    }
                }
            }
        }
        return list;
    }

    public EventRegistration findRegistrationById(int registrationId) throws SQLException {
        if (registrationId <= 0) {
            return null;
        }
        String sql = "SELECT r.id, r.student_id, s.student_id AS student_roll, s.full_name AS student_name, " +
                     "r.event_id, e.title AS event_title, c.name AS company_name, e.event_type, " +
                     "e.event_date, e.event_time, e.venue, e.mode, e.speaker, e.status AS event_status, " +
                     "r.status, r.skills_claimed, r.registered_at " +
                     "FROM event_registrations r " +
                     "JOIN students s ON r.student_id = s.id " +
                     "JOIN events e ON r.event_id = e.id " +
                     "JOIN companies c ON e.company_id = c.id " +
                     "WHERE r.id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, registrationId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToRegistration(conn, rs);
                    }
                }
            }
        }
        return null;
    }

    public boolean updateRegistrationStatus(int registrationId, String status) throws SQLException {
        String sql = "UPDATE event_registrations SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, status.trim().toUpperCase());
                stmt.setInt(2, registrationId);
                return stmt.executeUpdate() > 0;
            }
        }
    }

    public boolean markSkillsClaimed(int registrationId) throws SQLException {
        String sql = "UPDATE event_registrations SET skills_claimed = 1, " +
                     "status = CASE WHEN status = 'REGISTERED' THEN 'COMPLETED' ELSE status END " +
                     "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureTablesExist(conn);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, registrationId);
                return stmt.executeUpdate() > 0;
            }
        }
    }

    private void saveEventSkills(Connection conn, int eventId, List<String> skills) throws SQLException {
        if (skills == null || skills.isEmpty()) {
            return;
        }
        String sql = "INSERT IGNORE INTO event_skills (event_id, skill_name) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (String skill : skills) {
                if (skill != null && !skill.trim().isEmpty()) {
                    stmt.setInt(1, eventId);
                    stmt.setString(2, skill.trim());
                    stmt.addBatch();
                }
            }
            stmt.executeBatch();
        }
    }

    private List<String> getEventSkills(Connection conn, int eventId) throws SQLException {
        List<String> skills = new ArrayList<>();
        String sql = "SELECT skill_name FROM event_skills WHERE event_id = ? ORDER BY id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString("skill_name"));
                }
            }
        }
        return skills;
    }

    private CompanyEvent mapRowToEvent(Connection conn, ResultSet rs) throws SQLException {
        CompanyEvent event = new CompanyEvent();
        int id = rs.getInt("id");
        event.setId(id);
        event.setCompanyId(rs.getInt("company_id"));
        event.setCompanyName(rs.getString("company_name"));
        event.setTitle(rs.getString("title"));
        event.setEventType(rs.getString("event_type"));
        event.setDescription(rs.getString("description"));
        event.setEventDate(rs.getString("event_date"));
        event.setEventTime(rs.getString("event_time"));
        event.setVenue(rs.getString("venue"));
        event.setMode(rs.getString("mode"));
        event.setSpeaker(rs.getString("speaker"));
        event.setMaxSeats(rs.getInt("max_seats"));
        event.setStatus(rs.getString("status"));
        event.setRegisteredCount(rs.getInt("reg_count"));
        Timestamp ts = rs.getTimestamp("created_at");
        event.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        event.setSkillsTaught(getEventSkills(conn, id));
        return event;
    }

    private EventRegistration mapRowToRegistration(Connection conn, ResultSet rs) throws SQLException {
        EventRegistration reg = new EventRegistration();
        reg.setId(rs.getInt("id"));
        reg.setStudentId(rs.getInt("student_id"));
        reg.setStudentRollNumber(rs.getString("student_roll"));
        reg.setStudentName(rs.getString("student_name"));
        int eventId = rs.getInt("event_id");
        reg.setEventId(eventId);
        reg.setEventTitle(rs.getString("event_title"));
        reg.setCompanyName(rs.getString("company_name"));
        reg.setEventType(rs.getString("event_type"));
        reg.setEventDate(rs.getString("event_date"));
        reg.setEventTime(rs.getString("event_time"));
        reg.setVenue(rs.getString("venue"));
        reg.setMode(rs.getString("mode"));
        reg.setSpeaker(rs.getString("speaker"));
        reg.setEventStatus(rs.getString("event_status"));
        reg.setStatus(rs.getString("status"));
        reg.setSkillsClaimed(rs.getBoolean("skills_claimed"));
        Timestamp ts = rs.getTimestamp("registered_at");
        reg.setRegisteredAt(ts != null ? ts.toLocalDateTime() : null);
        reg.setSkillsTaught(getEventSkills(conn, eventId));
        return reg;
    }
}
