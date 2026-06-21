package com.crowdfunding.service;

import com.crowdfunding.dao.SponsorDAO;
import com.crowdfunding.model.Sponsor;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class SponsorService {

    private final SponsorDAO sponsorDAO = new SponsorDAO();
    private final Scanner scanner;

    public SponsorService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter info for new Sponsor:");

        Sponsor sponsor = new Sponsor(
                ConsoleTools.ask(scanner, "nickname"),
                ConsoleTools.askOptional(scanner, "bank account")
        );

        int id = sponsorDAO.insert(sponsor);
        System.out.println("New sponsor created with id: " + id);
    }

    public void Read() throws SQLException {
        System.out.print("Enter sponsor ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Sponsor> sponsor = sponsorDAO.findById(id);
        if (sponsor.isPresent()) {
            System.out.println(sponsor.get());
        } else {
            System.out.println("Sponsor with id " + id + " not found");
        }
    }

    public void Update() throws SQLException {
        System.out.print("Enter sponsor ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Sponsor> existing = sponsorDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Sponsor with id " + id + " not found");
            return;
        }

        System.out.println("Leave blank to keep current value");

        String nickname = ConsoleTools.askOptional(scanner, "nickname (current: " + existing.get().getNickname() + ")");
        String bankAccount = ConsoleTools.askOptional(scanner, "bank account (current: " + existing.get().getBank_account() + ")");

        Sponsor sponsor = new Sponsor(
                id,
                nickname != null ? nickname : existing.get().getNickname(),
                bankAccount != null ? bankAccount : existing.get().getBank_account()
        );

        boolean updated = sponsorDAO.update(sponsor);
        if (updated) {
            System.out.println("Sponsor updated successfully");
        } else {
            System.out.println("Failed to update sponsor");
        }
    }

    public void Delete() throws SQLException {
        System.out.print("Enter sponsor ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Sponsor> existing = sponsorDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Sponsor with id " + id + " not found");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean deleted = sponsorDAO.delete(id);
            if (deleted) {
                System.out.println("Sponsor deleted successfully");
            } else {
                System.out.println("Failed to delete sponsor");
            }
        } else {
            System.out.println("Deletion cancelled");
        }
    }

    public void ReadAll() throws SQLException {
        List<Sponsor> sponsors = sponsorDAO.findAll();
        if (sponsors.isEmpty()) {
            System.out.println("No sponsors found");
        } else {
            System.out.println("\n=== All Sponsors ===");
            for (Sponsor sponsor : sponsors) {
                System.out.println(sponsor);
            }
            System.out.println("Total: " + sponsors.size() + " sponsor(s)");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Sponsor> sponsors = sponsorDAO.findAll();
        if (sponsors.isEmpty()) {
            System.out.println("No sponsors found");
        } else {
            for (Sponsor sponsor : sponsors) {
                System.out.println(sponsor);
            }
        }
    }
}