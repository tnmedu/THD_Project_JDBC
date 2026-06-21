package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Supporting;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SupportingDAO {

    public List<Supporting> findAll() throws SQLException {
        String sql = "SELECT sponsor_id, project_id, amount FROM crowdfunding.supporting";
        List<Supporting> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Supporting> findBySponsorAndProject(int sponsorId, int projectId) throws SQLException {
        String sql = "SELECT sponsor_id, project_id, amount FROM crowdfunding.supporting WHERE sponsor_id = ? AND project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            ps.setInt(2, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Supporting> findBySponsorId(int sponsorId) throws SQLException {
        String sql = "SELECT sponsor_id, project_id, amount FROM crowdfunding.supporting WHERE sponsor_id = ?";
        List<Supporting> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public List<Supporting> findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT sponsor_id, project_id, amount FROM crowdfunding.supporting WHERE project_id = ?";
        List<Supporting> result = new ArrayList<>();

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

    public double getTotalAmountByProject(int projectId) throws SQLException {
        String sql = "SELECT SUM(amount) as total FROM crowdfunding.supporting WHERE project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
                return 0.0;
            }
        }
    }

    public void insert(Supporting supporting) throws SQLException {
        String sql = "INSERT INTO crowdfunding.supporting (sponsor_id, project_id, amount) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, supporting.getSponsor_id());
            ps.setInt(2, supporting.getProject_id());
            ps.setDouble(3, supporting.getAmount());
            ps.executeUpdate();
        }
    }

    public boolean delete(int sponsorId, int projectId) throws SQLException {
        String sql = "DELETE FROM crowdfunding.supporting WHERE sponsor_id = ? AND project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            ps.setInt(2, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    public int deleteBySponsorId(int sponsorId) throws SQLException {
        String sql = "DELETE FROM crowdfunding.supporting WHERE sponsor_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sponsorId);
            return ps.executeUpdate();
        }
    }

    public int deleteByProjectId(int projectId) throws SQLException {
        String sql = "DELETE FROM crowdfunding.supporting WHERE project_id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            return ps.executeUpdate();
        }
    }

    public double update(Supporting supporting) throws SQLException {
        String sql = "UPDATE crowdfunding.supporting SET amount = amount + ? WHERE sponsor_id = ? AND project_id = ? RETURNING amount";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, supporting.getAmount());
            ps.setInt(2, supporting.getSponsor_id());
            ps.setInt(3, supporting.getProject_id());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble("amount");
            } else {
                throw new SQLException("Failed to update donation, no row returned (оооооочень плохо!!!!!!!!!");
            }
        }
    }

    public double addDonation(Supporting supporting) throws SQLException {
        Optional<Supporting> existing = findBySponsorAndProject(supporting.getSponsor_id(), supporting.getProject_id());

        if (existing.isPresent()) {
            return update(supporting);
        } else {
            insert(supporting);
            return supporting.getAmount();
        }
    }

    public double decreaseAmount(int sponsorId, int projectId, double decrease_amount) throws SQLException {
        if (decrease_amount <= 0) throw new IllegalArgumentException("decrease_amount must be > 0!");

        Optional<Supporting> existing = findBySponsorAndProject(sponsorId, projectId);

        if (existing.isEmpty()) {
            throw new SQLException("no such connection with sponsor id:" + sponsorId + ", project id:" + projectId);
        }

        if (existing.get().getAmount() <= decrease_amount) {
            throw new SQLException("current amount < or = decrease_amount!");
        }

        String sql = "UPDATE crowdfunding.supporting SET amount = amount - ? " +
                "WHERE sponsor_id = ? AND project_id = ? AND amount > ? " +
                "RETURNING amount";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, decrease_amount);
            ps.setInt(2, sponsorId);
            ps.setInt(3, projectId);
            ps.setDouble(4, decrease_amount);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("amount");
                } else {
                    throw new SQLException("Unable to get amount!!!");
                }
            }
        }
    }

    private Supporting mapRow(ResultSet rs) throws SQLException {
        return new Supporting(
                rs.getInt("sponsor_id"),
                rs.getInt("project_id"),
                rs.getDouble("amount")
        );
    }
}