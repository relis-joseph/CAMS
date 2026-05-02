package com.church;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ContributionDAO {

//Save
public void save(Contribution c) {

        String sql = "INSERT INTO contributions(member_id, amount, date, type) VALUES(?,?,?,?)";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (c.getMember() == null) {
                throw new IllegalStateException("Member cannot be null");
            }

            ps.setInt(1, c.getMember().getId());
            ps.setDouble(2, c.getAmount());
            ps.setDate(3, Date.valueOf(c.getDate()));
            ps.setString(4, c.getType());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // get all
    public List<Contribution> getAll() {

        List<Contribution> list = new ArrayList<>();

        String sql = "SELECT * FROM contributions";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Contribution c = new Contribution();

                c.setId(rs.getInt("id"));
                c.setAmount(rs.getDouble("amount"));
                c.setDate(rs.getDate("date").toLocalDate());
                c.setType(rs.getString("type"));

                Member m = new Member();
                m.setId(rs.getInt("member_id"));
                c.setMember(m);

                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}