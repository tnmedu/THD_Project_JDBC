package com.crowdfunding.service;

import com.crowdfunding.dao.MilestoneDAO;
import com.crowdfunding.model.Milestone;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MilestoneService {

    private final MilestoneDAO milestoneDAO = new MilestoneDAO();
    private final Scanner scanner;

    public MilestoneService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter info for new Milestone:");

        Milestone milestone = new Milestone(
                Integer.parseInt(ConsoleTools.ask(scanner, "number")),
                ConsoleTools.ask(scanner, "name"),
                Integer.parseInt(ConsoleTools.ask(scanner, "project id")),
                ConsoleTools.ask(scanner, "description"),
                ConsoleTools.ask(scanner, "metrics"),
                ConsoleTools.askOptional(scanner, "spending stats"),
                LocalDate.parse(ConsoleTools.ask(scanner, "start date (YYYY-MM-DD)")),
                LocalDate.parse(ConsoleTools.ask(scanner, "end date (YYYY-MM-DD)")),
                false
        );

        int id = milestoneDAO.insert(milestone);
        System.out.println("New milestone created with id: " + id);
    }

    public void Read() throws SQLException {
        System.out.print("Enter milestone ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Milestone> milestone = milestoneDAO.findById(id);
        if (milestone.isPresent()) {
            System.out.println(milestone.get());
        } else {
            System.out.println("Milestone with id " + id + " not found");
        }
    }

    public void Update() throws SQLException {
        System.out.print("Enter milestone ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Milestone> existing = milestoneDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Milestone with id " + id + " not found");
            return;
        }

        System.out.println("Leave blank to keep current value");

        String number = ConsoleTools.askOptional(scanner, "number (current: " + existing.get().getNumber() + ")");
        String name = ConsoleTools.askOptional(scanner, "name (current: " + existing.get().getName() + ")");
        String projectId = ConsoleTools.askOptional(scanner, "project id (current: " + existing.get().getProject_id() + ")");
        String description = ConsoleTools.askOptional(scanner, "description (current: " + existing.get().getDescription() + ")");
        String metrics = ConsoleTools.askOptional(scanner, "metrics (current: " + existing.get().getMetrics() + ")");
        String spendingStats = ConsoleTools.askOptional(scanner, "spending stats (current: " + existing.get().getSpending_stats() + ")");
        String startDate = ConsoleTools.askOptional(scanner, "start date (current: " + existing.get().getStart_date() + ")");
        String endDate = ConsoleTools.askOptional(scanner, "end date (current: " + existing.get().getEnd_date() + ")");
        String finished = ConsoleTools.askOptional(scanner, "finished (true/false) (current: " + existing.get().isFinished() + ")");

        Milestone milestone = new Milestone(
                id,
                number != null ? Integer.parseInt(number) : existing.get().getNumber(),
                name != null ? name : existing.get().getName(),
                projectId != null ? Integer.parseInt(projectId) : existing.get().getProject_id(),
                description != null ? description : existing.get().getDescription(),
                metrics != null ? metrics : existing.get().getMetrics(),
                spendingStats != null ? spendingStats : existing.get().getSpending_stats(),
                startDate != null ? LocalDate.parse(startDate) : existing.get().getStart_date(),
                endDate != null ? LocalDate.parse(endDate) : existing.get().getEnd_date(),
                finished != null ? Boolean.parseBoolean(finished) : existing.get().isFinished()
        );

        boolean updated = milestoneDAO.update(milestone);
        if (updated) {
            System.out.println("Milestone updated successfully");
        } else {
            System.out.println("Failed to update milestone");
        }
    }

    public void Delete() throws SQLException {
        System.out.print("Enter milestone ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Milestone> existing = milestoneDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Milestone with id " + id + " not found");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean deleted = milestoneDAO.delete(id);
            if (deleted) {
                System.out.println("Milestone deleted successfully");
            } else {
                System.out.println("Failed to delete milestone");
            }
        } else {
            System.out.println("Deletion cancelled");
        }
    }

    public void ReadAll() throws SQLException {
        System.out.print("Show ALL milestones [1], or related to some project [2]? ");

        switch (scanner.nextLine().trim()) {
            case "1" -> {
                List<Milestone> milestones = milestoneDAO.findAll();
                if (milestones.isEmpty()) {
                    System.out.println("No milestones found");
                } else {
                    System.out.println("\n=== All Milestones ===");
                    for (Milestone milestone : milestones) {
                        System.out.println(milestone);
                    }
                    System.out.println("Total: " + milestones.size() + " milestone(s)");
                }
            }
            case "2" -> {
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                List<Milestone> milestones = milestoneDAO.findByProjectId(projectId);
                if (milestones.isEmpty()) {
                    System.out.println("No milestones found for project " + projectId);
                } else {
                    System.out.println("\n=== Milestones for Project " + projectId + " ===");
                    for (Milestone milestone : milestones) {
                        System.out.println(milestone);
                    }
                    System.out.println("Total: " + milestones.size() + " milestone(s)");
                }
            }
            default -> System.out.println("Invalid choice");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Milestone> milestones = milestoneDAO.findAll();
        if (milestones.isEmpty()) {
            System.out.println("No milestones found");
        } else {
            for (Milestone milestone : milestones) {
                System.out.println(milestone);
            }
        }
    }
}