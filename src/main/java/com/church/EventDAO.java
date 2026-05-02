package com.church;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class EventDAO {

    // get all
    public List<Event> getAll() {

        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Event e = new Event(
                        rs.getString("name"),
                        rs.getString("date")
                );
                e.setId(rs.getInt("id"));

                // Load attendees for this event
                e.setAttendees(loadAttendees(e.getId(), conn));

                list.add(e);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return list;
    }

    private List<Member> loadAttendees(int eventId, Connection conn) throws Exception {

        List<Member> list = new ArrayList<>();
        String sql = "SELECT m.* FROM members m " +
                "JOIN event_attendance ea ON m.id = ea.member_id " +
                "WHERE ea.event_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Use constructor with name and email
                    Member m = new Member(
                            rs.getString("name"),
                            rs.getString("email")  // <-- must include email
                    );
                    m.setId(rs.getInt("id")); // set the database ID
                    list.add(m);
                }
            }
        }

        return list;
    }

    // Save
    public void save(Event e) {

        String sql = "INSERT INTO events(name, date) VALUES(?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getDate());

            ps.executeUpdate();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    //Update
    public void update(Event e) {

        String sql = "UPDATE events SET name=?, date=? WHERE id=?";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getDate());
            ps.setInt(3, e.getId());

            ps.executeUpdate();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Delete
    public void delete(int id) {

        String sql = "DELETE FROM events WHERE id=?";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ps.executeUpdate();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}