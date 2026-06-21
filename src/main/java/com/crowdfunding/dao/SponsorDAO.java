package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Sponsor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SponsorDAO {

    public List<Sponsor> findAll() throws SQLException {
        String sql = "SELECT id, nickname, bank_account FROM crowdfunding.sponsors";
        List<Sponsor> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Sponsor> findById(int id) throws SQLException {
        String sql = "SELECT id, nickname, bank_account FROM crowdfunding.sponsors WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Sponsor> findByNickname(String nickname) throws SQLException {
        String sql = "SELECT id, nickname, bank_account FROM crowdfunding.sponsors WHERE nickname = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nickname);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Sponsor sponsor) throws SQLException {
        String sql = "INSERT INTO crowdfunding.sponsors (nickname, bank_account) VALUES (?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, sponsor.getNickname());
            ps.setString(2, sponsor.getBank_account());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    sponsor.setId(id);
                    return id;
                }
            }
            throw new SQLException("Unable to get key!!!");
        }
    }

    public boolean update(Sponsor sponsor) throws SQLException {
        String sql = "UPDATE crowdfunding.sponsors SET nickname = ?, bank_account = ? WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sponsor.getNickname());
            ps.setString(2, sponsor.getBank_account());
            ps.setInt(3, sponsor.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.sponsors WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Sponsor mapRow(ResultSet rs) throws SQLException {
        return new Sponsor(
                rs.getInt("id"),
                rs.getString("nickname"),
                rs.getString("bank_account")
        );
    }
}