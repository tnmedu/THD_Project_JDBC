package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Reward;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RewardDAO {

    public List<Reward> findAll() throws SQLException {
        String sql = "SELECT id, project_id, min_value, max_value, reward FROM crowdfunding.rewards";
        List<Reward> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Reward> findById(int id) throws SQLException {
        String sql = "SELECT id, project_id, min_value, max_value, reward FROM crowdfunding.rewards WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Reward> findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT id, project_id, min_value, max_value, reward FROM crowdfunding.rewards WHERE project_id = ?";
        List<Reward> result = new ArrayList<>();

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

    public int insert(Reward reward) throws SQLException {
        String sql = "INSERT INTO crowdfunding.rewards (project_id, min_value, max_value, reward) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reward.getProject_id());
            ps.setDouble(2, reward.getMin_value());
            ps.setDouble(3, reward.getMax_value());
            ps.setString(4, reward.getReward());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    reward.setId(id);
                    return id;
                }
            }
            throw new SQLException("Unable to get key!!!");
        }
    }

    public boolean update(Reward reward) throws SQLException {
        String sql = "UPDATE crowdfunding.rewards SET project_id = ?, min_value = ?, max_value = ?, reward = ? WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reward.getProject_id());
            ps.setDouble(2, reward.getMin_value());
            ps.setDouble(3, reward.getMax_value());
            ps.setString(4, reward.getReward());
            ps.setInt(5, reward.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.rewards WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int deleteByProjectId(int projectId) throws SQLException {
        String sql = "DELETE FROM crowdfunding.rewards WHERE project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            return ps.executeUpdate();
        }
    }

    private Reward mapRow(ResultSet rs) throws SQLException {
        return new Reward(
                rs.getInt("id"),
                rs.getInt("project_id"),
                rs.getDouble("min_value"),
                rs.getDouble("max_value"),
                rs.getString("reward")
        );
    }
}