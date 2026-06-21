package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectDAO {

    public List<Project> findAll() throws SQLException {
        String sql = "SELECT id, name, target_sum, description, date_creation, date_closing, business_plan, status, author_id " +
                "FROM crowdfunding.projects";
        List<Project> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Project> findById(int id) throws SQLException {
        String sql = "SELECT id, name, target_sum, description, date_creation, date_closing, business_plan, status, author_id " +
                "FROM crowdfunding.projects WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Project> findByName(String name) throws SQLException {
        String sql = "SELECT id, name, target_sum, description, date_creation, date_closing, business_plan, status, author_id " +
                "FROM crowdfunding.projects WHERE name = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Project project) throws SQLException {
        String sql = "INSERT INTO crowdfunding.projects (name, target_sum, description, date_creation, date_closing, business_plan, status, author_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, CAST(? AS statuses), ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, project.getName());
            ps.setDouble(2, project.getTarget_sum());
            ps.setString(3, project.getDescription());
            ps.setTimestamp(4, Timestamp.valueOf(project.getDate_creation()));
            ps.setTimestamp(5, Timestamp.valueOf(project.getDate_closing()));
            ps.setString(6, project.getBusiness_plan());
            ps.setString(7, project.getStatus().toString());
            ps.setInt(8, project.getAuthor_id());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    project.setId(id);
                    return id;
                }
            }
            throw new SQLException("Unable to get key!!!");
        }
    }

    public boolean update(Project project) throws SQLException {
        String sql = "UPDATE crowdfunding.projects SET name = ?, target_sum = ?, description = ?, " +
                "date_creation = ?, date_closing = ?, business_plan = ?, status = CAST(? AS statuses), author_id = ? " +
                "WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, project.getName());
            ps.setDouble(2, project.getTarget_sum());
            ps.setString(3, project.getDescription());
            ps.setTimestamp(4, Timestamp.valueOf(project.getDate_creation()));
            ps.setTimestamp(5, Timestamp.valueOf(project.getDate_closing()));
            ps.setString(6, project.getBusiness_plan());
            ps.setString(7, project.getStatus().toString());
            ps.setInt(8, project.getAuthor_id());
            ps.setInt(9, project.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.projects WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Project mapRow(ResultSet rs) throws SQLException {
        return new Project(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getDouble("target_sum"),
                rs.getString("description"),
                rs.getTimestamp("date_creation").toLocalDateTime(),
                rs.getTimestamp("date_closing").toLocalDateTime(),
                rs.getString("business_plan"),
                Project.Status.fromString(rs.getString("status")),
                rs.getInt("author_id")
        );
    }
}