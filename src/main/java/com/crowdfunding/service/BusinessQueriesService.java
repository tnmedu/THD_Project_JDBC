package com.crowdfunding.service;

import com.crowdfunding.db.ConnectionManager;

import java.sql.*;
import java.util.Scanner;

public class BusinessQueriesService {

    private final Scanner scanner;

    public BusinessQueriesService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void TopSupporters() throws SQLException {

        System.out.println("\nTop 3 donaters of all time");

        String sql = """
                SELECT s.id, s.nickname, SUM(sup.amount) AS total_donated
                FROM crowdfunding.sponsors as s
                LEFT JOIN crowdfunding.supporting as sup ON s.id = sup.sponsor_id
                GROUP BY s.id, s.nickname
                ORDER BY total_donated DESC
                LIMIT 3
                """;

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;
            System.out.println("─".repeat(80));

            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String nickname = rs.getString("nickname");
                double total = rs.getDouble("total_donated");

                System.out.printf("%d. %-15s | %.2f%n", place, nickname, total);
                place++;
            }

            if (!hasData) {
                System.out.println("No donations yet.");
            }
        }
    }

    public void MostExpensive() throws SQLException {

        System.out.println("\nTop 3 most expensive projects");

        String sql = """
                SELECT p.id, p.name, p.target_sum, p.status, CONCAT(a.first_name, ' ', a.last_name) AS author_name
                FROM crowdfunding.projects AS p
                LEFT JOIN crowdfunding.authors AS a on p.author_id = a.id
                ORDER BY target_sum DESC
                LIMIT 3
                """;

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;
            System.out.println("─".repeat(80));

            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double target_sum = rs.getDouble("target_sum");
                String status = rs.getString("status");
                String author_name = rs.getString("author_name");

                System.out.printf("%d. %-20s | target_sum = %,20.2f | current status - %-10s, author: %-20s%n", place, name, target_sum, status, author_name);
                place++;
            }

            if (!hasData) {
                System.out.println("No donations yet.");
            }
        }

    }

    public void PoorlySponsored() throws SQLException {

        System.out.println("\nProjects with poor funding:");

        String sql = """
                SELECT p.id, p.name, p.target_sum, p.status, CONCAT(a.first_name, ' ', a.last_name) AS author_name, SUM(sup.amount) AS collected, p.date_closing
                FROM crowdfunding.projects p
                LEFT JOIN crowdfunding.authors a ON p.author_id = a.id
                LEFT JOIN crowdfunding.supporting sup ON p.id = sup.project_id
                WHERE p.status != 'dead' AND p.status != 'finished'
                GROUP BY p.id, p.name, p.target_sum, p.status, a.first_name, a.last_name, p.date_closing
                HAVING SUM(sup.amount) < p.target_sum * 0.25
                ORDER BY (SUM(sup.amount) / p.target_sum)
                LIMIT 5
                """;
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;
            System.out.println("─".repeat(80));

            while (rs.next()) {
                hasData = true;
                String name = rs.getString("name");
                double target = rs.getDouble("target_sum");
                double collected = rs.getDouble("collected");
                String status = rs.getString("status");
                String authorName = rs.getString("author_name");
                double percent = target > 0 ? (collected / target) * 100 : 0;
                Timestamp dateClosing = rs.getTimestamp("date_closing");

                System.out.printf("%d. %-25s | collected: %,12.2f / %,12.2f (%.1f%%) | status: %-12s | author: %-20s | closing: %s%n",
                        place, name, collected, target, percent, status, authorName, dateClosing);
                place++;
            }

            if (!hasData) {
                System.out.println("All active projects have collected more than 50% of target or no data present.");
            }
        }

    }

    public void MostSuccessfulAuthors() throws SQLException {

        System.out.println("\nMost successful authors:");

        String sql = """
                SELECT CONCAT_WS(' ', a.first_name, a.last_name, a.patronymic) AS author_name, COUNT(p.id) AS finished_projects
                FROM crowdfunding.authors a
                JOIN crowdfunding.projects p ON a.id = p.author_id
                WHERE p.status = 'finished'
                GROUP BY a.id, a.first_name, a.last_name, a.patronymic
                ORDER BY finished_projects DESC
                LIMIT 3
                """;

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;
            System.out.println("─".repeat(80));

            while (rs.next()) {
                hasData = true;
                String authorName = rs.getString("author_name");
                int finishedProjects = rs.getInt("finished_projects");

                System.out.printf("%d. %-25s | finished projects: %d%n",
                        place, authorName, finishedProjects);
                place++;
            }

            if (!hasData) {
                System.out.println("No finished projects found.");
            }
            System.out.println("─".repeat(80));
        }

    }

    public void LoadingProjects() throws SQLException {
        System.out.println("\nTop 3 projects by collected percentage:");
        System.out.println("─".repeat(80));

        String topSql = """
                SELECT p.id, p.name, p.target_sum, p.status, 
                       CONCAT_WS(' ', a.first_name, a.last_name) AS author_name,
                       SUM(sup.amount) AS collected
                FROM crowdfunding.projects p
                LEFT JOIN crowdfunding.authors a ON p.author_id = a.id
                LEFT JOIN crowdfunding.supporting sup ON p.id = sup.project_id
                WHERE p.status != 'dead'
                GROUP BY p.id, p.name, p.target_sum, p.status, a.first_name, a.last_name
                HAVING SUM(sup.amount) > 0
                ORDER BY (SUM(sup.amount) / p.target_sum) DESC
                LIMIT 3
                """;

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(topSql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String name = rs.getString("name");
                double target = rs.getDouble("target_sum");
                double collected = rs.getDouble("collected");
                String status = rs.getString("status");
                String authorName = rs.getString("author_name");
                double percent = target > 0 ? (collected / target) * 100 : 0;

                String line = LoadingLineDrawer(target, collected);

                System.out.printf("%d. %-25s | collected: %,15.2f / %,15.2f | %-12s (%.1f%%) | status: %-12s | author: %-20s%n",
                        place, name, collected, target, line, percent, status, authorName);
                place++;
            }

            if (!hasData) {
                System.out.println("No projects with donations found.");
            }
        }

        System.out.println("\nBottom 3 projects by collected percentage:");
        System.out.println("─".repeat(80));

        String bottomSql = """
                SELECT p.id, p.name, p.target_sum, p.status, 
                       CONCAT_WS(' ', a.first_name, a.last_name) AS author_name,
                       SUM(sup.amount) AS collected
                FROM crowdfunding.projects p
                LEFT JOIN crowdfunding.authors a ON p.author_id = a.id
                LEFT JOIN crowdfunding.supporting sup ON p.id = sup.project_id
                WHERE p.status != 'dead' AND p.status != 'finished'
                GROUP BY p.id, p.name, p.target_sum, p.status, a.first_name, a.last_name
                HAVING SUM(sup.amount) > 0
                ORDER BY (SUM(sup.amount) / p.target_sum)
                LIMIT 3
                """;

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(bottomSql);
             ResultSet rs = ps.executeQuery()) {

            int place = 1;
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String name = rs.getString("name");
                double target = rs.getDouble("target_sum");
                double collected = rs.getDouble("collected");
                String status = rs.getString("status");
                String authorName = rs.getString("author_name");
                double percent = target > 0 ? (collected / target) * 100 : 0;

                String line = LoadingLineDrawer(target, collected);

                System.out.printf("%d. %-25s | collected: %,15.2f / %,15.2f | %-12s (%.1f%%) | status: %-12s | author: %-20s%n",
                        place, name, collected, target, line, percent, status, authorName);
                place++;
            }

            if (!hasData) {
                System.out.println("No active projects with donations found.");
            }
        }
    }

    private static String LoadingLineDrawer(double total, double current) {
        double percent = current / total;

        String line = "[";
        int complete = (int) Math.round(percent * 10);
        for (int i = 0; i < complete; i++) {
            line += "#";
        }

        for (int i = 0; i < 10 - complete; i++) {
            line += "-";
        }

        line += "]";
        return line;
    }
}
