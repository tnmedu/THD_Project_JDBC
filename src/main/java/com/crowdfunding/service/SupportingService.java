package com.crowdfunding.service;

import com.crowdfunding.dao.SupportingDAO;
import com.crowdfunding.model.Supporting;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class SupportingService {

    private final SupportingDAO supportingDAO = new SupportingDAO();
    private final Scanner scanner;

    public SupportingService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter donation info:");

        int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
        int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
        double amount = Double.parseDouble(ConsoleTools.ask(scanner, "amount"));

        Supporting supporting = new Supporting(sponsorId, projectId, amount);
        supportingDAO.addDonation(supporting);

        System.out.println("Donation added successfully!");
    }

    public void Read() throws SQLException {
        System.out.print("""
                [1] By sponsor
                [2] By project
                [3] Specific pair
                > """);

        switch (scanner.nextLine().trim()) {
            case "1" -> {
                int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
                List<Supporting> list = supportingDAO.findBySponsorId(sponsorId);
                if (list.isEmpty()) {
                    System.out.println("No donations found");
                } else {
                    for (Supporting s : list) {
                        System.out.println(s);
                    }
                }
            }
            case "2" -> {
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                List<Supporting> list = supportingDAO.findByProjectId(projectId);
                if (list.isEmpty()) {
                    System.out.println("No donations found");
                } else {
                    for (Supporting s : list) {
                        System.out.println(s);
                    }
                }
            }
            case "3" -> {
                int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                Optional<Supporting> donation = supportingDAO.findBySponsorAndProject(sponsorId, projectId);
                if (donation.isPresent()) {
                    System.out.println(donation.get());
                } else {
                    System.out.println("No donation found");
                }
            }
            default -> System.out.println("Invalid choice");
        }
    }

    public void Update() throws SQLException {
        System.out.println("Add more to existing donation:");

        int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
        int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
        double additionalAmount = Double.parseDouble(ConsoleTools.ask(scanner, "additional amount"));

        Optional<Supporting> existing = supportingDAO.findBySponsorAndProject(sponsorId, projectId);
        if (existing.isEmpty()) {
            System.out.println("No existing donation found. Use Create instead.");
            return;
        }

        supportingDAO.addDonation(new Supporting(sponsorId, projectId, additionalAmount));
        System.out.println("Added " + additionalAmount + " to donation");
    }

    public void Delete() throws SQLException {
        System.out.print("""
                [1] Delete specific pair
                [2] Delete all by sponsor
                [3] Delete all by project
                > """);

        switch (scanner.nextLine().trim()) {
            case "1" -> {
                int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                boolean deleted = supportingDAO.delete(sponsorId, projectId);
                System.out.println(deleted ? "Deleted" : "Not found");
            }
            case "2" -> {
                int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
                int count = supportingDAO.deleteBySponsorId(sponsorId);
                System.out.println("Deleted " + count + " donations");
            }
            case "3" -> {
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                int count = supportingDAO.deleteByProjectId(projectId);
                System.out.println("Deleted " + count + " donations");
            }
            default -> System.out.println("Invalid choice");
        }
    }

    public void ReadAll() throws SQLException {
        System.out.print("Show ALL donations [1], by sponsor [2], or by project [3]? ");

        switch (scanner.nextLine().trim()) {
            case "1" -> {
                List<Supporting> donations = supportingDAO.findAll();
                if (donations.isEmpty()) {
                    System.out.println("No donations found");
                } else {
                    System.out.println("\n=== All Donations ===");
                    double total = 0;
                    for (Supporting donation : donations) {
                        System.out.println(donation);
                        total += donation.getAmount();
                    }
                    System.out.println("Total: " + donations.size() + " donation(s)");
                    System.out.println("Total amount: " + total);
                }
            }
            case "2" -> {
                int sponsorId = Integer.parseInt(ConsoleTools.ask(scanner, "sponsor id"));
                List<Supporting> donations = supportingDAO.findBySponsorId(sponsorId);
                if (donations.isEmpty()) {
                    System.out.println("No donations found for sponsor with id:" + sponsorId);
                } else {
                    System.out.println("\n=== Donations by Sponsor " + sponsorId + " ===");
                    double total = 0;
                    for (Supporting donation : donations) {
                        System.out.println(donation);
                        total += donation.getAmount();
                    }
                    System.out.println("Total: " + donations.size() + " donation(s)");
                    System.out.println("Total amount: " + total);
                }
            }
            case "3" -> {
                int projectId = Integer.parseInt(ConsoleTools.ask(scanner, "project id"));
                List<Supporting> donations = supportingDAO.findByProjectId(projectId);
                if (donations.isEmpty()) {
                    System.out.println("No donations found for project with id:" + projectId);
                } else {
                    System.out.println("\n=== Donations for Project " + projectId + " ===");
                    double total = 0;
                    for (Supporting donation : donations) {
                        System.out.println(donation);
                        total += donation.getAmount();
                    }
                    System.out.println("Total: " + donations.size() + " donation(s)");
                    System.out.println("Total amount: " + total);
                }
            }
            default -> System.out.println("Invalid choice");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Supporting> donations = supportingDAO.findAll();
        if (donations.isEmpty()) {
            System.out.println("No donations found");
        } else {
            double total = 0;
            for (Supporting donation : donations) {
                System.out.println(donation);
                total += donation.getAmount();
            }
            System.out.println("Total amount: " + total);
        }
    }
}