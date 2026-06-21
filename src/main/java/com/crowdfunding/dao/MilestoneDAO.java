package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Milestone;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MilestoneDAO {

    public List<Milestone> findAll() throws SQLException {
        String sql = "SELECT id, number, name, project_id, description, metrics, spending_stats, start_date, end_date, finished " +
                "FROM crowdfunding.milestones";
        List<Milestone> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Milestone> findById(int id) throws SQLException {
        String sql = "SELECT id, number, name, project_id, description, metrics, spending_stats, start_date, end_date, finished " +
                "FROM crowdfunding.milestones WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Milestone> findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT id, number, name, project_id, description, metrics, spending_stats, start_date, end_date, finished " +
                "FROM crowdfunding.milestones WHERE project_id = ? ORDER BY number";
        List<Milestone> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    public int insert(Milestone milestone) throws SQLException {
        String sql = "INSERT INTO crowdfunding.milestones (number, name, project_id, description, metrics, spending_stats, start_date, end_date, finished) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, milestone.getNumber());
            ps.setString(2, milestone.getName());
            ps.setInt(3, milestone.getProject_id());
            ps.setString(4, milestone.getDescription());
            ps.setString(5, milestone.getMetrics());
            ps.setString(6, milestone.getSpending_stats());
            ps.setTimestamp(7, Timestamp.valueOf(milestone.getStart_date().atStartOfDay()));
            ps.setTimestamp(8, Timestamp.valueOf(milestone.getEnd_date().atStartOfDay()));
            ps.setBoolean(9, milestone.isFinished());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    milestone.setId(id);
                    return id;
                }
            }
            throw new SQLException("Unable to get key!!!");
        }
    }

    public boolean update(Milestone milestone) throws SQLException {
        String sql = "UPDATE crowdfunding.milestones SET number = ?, name = ?, project_id = ?, description = ?, " +
                "metrics = ?, spending_stats = ?, start_date = ?, end_date = ?, finished = ? WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, milestone.getNumber());
            ps.setString(2, milestone.getName());
            ps.setInt(3, milestone.getProject_id());
            ps.setString(4, milestone.getDescription());
            ps.setString(5, milestone.getMetrics());
            ps.setString(6, milestone.getSpending_stats());
            ps.setTimestamp(7, Timestamp.valueOf(milestone.getStart_date().atStartOfDay()));
            ps.setTimestamp(8, Timestamp.valueOf(milestone.getEnd_date().atStartOfDay()));
            ps.setBoolean(9, milestone.isFinished());
            ps.setInt(10, milestone.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.milestones WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Milestone mapRow(ResultSet rs) throws SQLException {
        return new Milestone(
                rs.getInt("id"),
                rs.getInt("number"),
                rs.getString("name"),
                rs.getInt("project_id"),
                rs.getString("description"),
                rs.getString("metrics"),
                rs.getString("spending_stats"),
                rs.getTimestamp("start_date").toLocalDateTime().toLocalDate(),
                rs.getTimestamp("end_date").toLocalDateTime().toLocalDate(),
                rs.getBoolean("finished")
        );
    }
}