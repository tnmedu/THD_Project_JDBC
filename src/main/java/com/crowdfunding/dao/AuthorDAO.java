package com.crowdfunding.dao;

import com.crowdfunding.db.ConnectionManager;
import com.crowdfunding.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDAO {

    public List<Author> findAll() throws SQLException {
        String sql = "SELECT id, first_name, last_name, patronymic, description, bank_account FROM crowdfunding.authors";
        List<Author> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    public Optional<Author> findById(int id) throws SQLException {
        String sql = "SELECT id, first_name, last_name, patronymic, description, bank_account FROM crowdfunding.authors WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Author> findByFullName(String firstName, String lastName) throws SQLException {
        String sql = "SELECT id, first_name, last_name, patronymic, description, bank_account FROM crowdfunding.authors " +
                "WHERE first_name = ? AND last_name = ?";
        List<Author> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    public List<Author> findByFullName(String firstName, String lastName, String patronymic) throws SQLException {
        String sql = "SELECT id, first_name, last_name, patronymic, description, bank_account FROM crowdfunding.authors " +
                "WHERE first_name = ? AND last_name = ? AND patronymic = ?";
        List<Author> result = new ArrayList<>();

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, patronymic);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    public static int insert(Author author) throws SQLException {
        String sql = "INSERT INTO crowdfunding.authors (first_name, last_name, patronymic, description, bank_account)" +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            ps.setString(3, author.getPatronymic());
            ps.setString(4, author.getDescription());
            ps.setString(5, author.getBankInfo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    author.setId(id);
                    return id;
                }
            }
            throw new SQLException("Unable to get key!!!");
        }
    }

    public boolean update(Author author) throws SQLException {
        String sql = "UPDATE crowdfunding.authors SET first_name = ?, last_name = ?, patronymic = ?, description = ?, bank_account = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, author.getFirstName());
            ps.setString(2, author.getLastName());
            ps.setString(3, author.getPatronymic());
            ps.setString(4, author.getDescription());
            ps.setString(5, author.getBankInfo());
            ps.setInt(6, author.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM crowdfunding.authors WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }



    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("patronymic"),
                rs.getString("description"),
                rs.getString("bank_account")
        );
    }
}
