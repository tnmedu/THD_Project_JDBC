package com.crowdfunding.service;

import com.crowdfunding.dao.RewardDAO;
import com.crowdfunding.model.Reward;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class RewardService {

    private final RewardDAO rewardDAO = new RewardDAO();
    private final Scanner scanner;

    public RewardService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter info for new Reward:");

        Reward reward = new Reward(
                Integer.parseInt(ConsoleTools.ask(scanner, "project id")),
                Double.parseDouble(ConsoleTools.ask(scanner, "min value")),
                Double.parseDouble(ConsoleTools.ask(scanner, "max value")),
                ConsoleTools.ask(scanner, "reward description")
        );

        int id = rewardDAO.insert(reward);
        System.out.println("New reward created with id: " + id);
    }

    public void Read() throws SQLException {
        System.out.print("Enter reward ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Reward> reward = rewardDAO.findById(id);
        if (reward.isPresent()) {
            System.out.println(reward.get());
        } else {
            System.out.println("Reward with id " + id + " not found");
        }
    }

    public void Update() throws SQLException {
        System.out.print("Enter reward ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Reward> existing = rewardDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Reward with id " + id + " not found");
            return;
        }

        System.out.println("Leave blank to keep current value");

        String projectId = ConsoleTools.askOptional(scanner, "project id (current: " + existing.get().getProject_id() + ")");
        String minValue = ConsoleTools.askOptional(scanner, "min value (current: " + existing.get().getMin_value() + ")");
        String maxValue = ConsoleTools.askOptional(scanner, "max value (current: " + existing.get().getMax_value() + ")");
        String rewardDesc = ConsoleTools.askOptional(scanner, "reward description (current: " + existing.get().getReward() + ")");

        Reward reward = new Reward(
                id,
                projectId != null ? Integer.parseInt(projectId) : existing.get().getProject_id(),
                minValue != null ? Double.parseDouble(minValue) : existing.get().getMin_value(),
                maxValue != null ? Double.parseDouble(maxValue) : existing.get().getMax_value(),
                rewardDesc != null ? rewardDesc : existing.get().getReward()
        );

        boolean updated = rewardDAO.update(reward);
        if (updated) {
            System.out.println("Reward updated successfully");
        } else {
            System.out.println("Failed to update reward");
        }
    }

    public void Delete() throws SQLException {
        System.out.print("Enter reward ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Reward> existing = rewardDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Reward with id " + id + " not found");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean deleted = rewardDAO.delete(id);
            if (deleted) {
                System.out.println("Reward deleted successfully");
            } else {
                System.out.println("Failed to delete reward");
            }
        } else {
            System.out.println("Deletion cancelled");
        }
    }

    public void ReadAll() throws SQLException {
        System.out.print("Show ALL rewards [1], or related to some project [2]? ");

        switch (scanner.nextLine().trim()) {
            case "1" -> {
                List<Reward> rewards = rewardDAO.findAll();
                if (rewards.isEmpty()) {
                    System.out.println("No rewards found");
                } else {
                    System.out.println("\n=== All Rewards ===");
                    for (Reward reward : rewards) {
                        System.out.println(reward);
                    }
                    System.out.println("Total: " + rewards.size() + " reward(s)");
                }
            }
            case "2" -> {
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                List<Reward> rewards = rewardDAO.findByProjectId(projectId);
                if (rewards.isEmpty()) {
                    System.out.println("No rewards found for project with id:" + projectId);
                } else {
                    System.out.println("\n=== Rewards for Project " + projectId + " ===");
                    for (Reward reward : rewards) {
                        System.out.println(reward);
                    }
                    System.out.println("Total: " + rewards.size() + " reward(s)");
                }
            }
            default -> System.out.println("Invalid choice");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Reward> rewards = rewardDAO.findAll();
        if (rewards.isEmpty()) {
            System.out.println("No rewards found");
        } else {
            for (Reward reward : rewards) {
                System.out.println(reward);
            }
        }
    }
}