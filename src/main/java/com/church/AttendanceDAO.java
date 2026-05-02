package com.church;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class AttendanceDAO {

    //Save
    public void saveAttendance(int memberId, String key) {
        String sql = "INSERT INTO member_attendance(member_id, attendance_key) VALUES(?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setString(2, key);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Delete
    public void deleteAttendance(int memberId, String key) {
        String sql = "DELETE FROM member_attendance WHERE member_id=? AND attendance_key=?";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setString(2, key);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //GetAttendance
    public Set<String> getAttendanceByMember(int memberId) {
        Set<String> attendance = new HashSet<>();

        String sql = "SELECT attendance_key FROM member_attendance WHERE member_id=?";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                attendance.add(rs.getString("attendance_key"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return attendance;
    }
}