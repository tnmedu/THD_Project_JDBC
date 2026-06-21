package com.crowdfunding.service;

import com.crowdfunding.dao.AuthorDAO;
import com.crowdfunding.model.Author;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class AuthorService {

    private final AuthorDAO authorDAO = new AuthorDAO();
    private final Scanner scanner;

    public AuthorService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter info for new Author:");

        Author author = new Author(
                ConsoleTools.ask(scanner, "first name"),
                ConsoleTools.ask(scanner, "last name"),
                ConsoleTools.askOptional(scanner, "patronymic"),
                ConsoleTools.ask(scanner, "description"),
                ConsoleTools.askOptional(scanner, "bank info")
        );

        int id = AuthorDAO.insert(author);
        System.out.println("New author created with id:" + id);
    }

    public void Read() throws SQLException {
        System.out.print("Enter author ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Author> author = authorDAO.findById(id);
        if (author.isPresent()) {
            System.out.println(author.get());
        } else {
            System.out.println("Author with id " + id + " not found");
        }

    }

    public void Update() throws SQLException {
        System.out.print("Enter author ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Author> existing = authorDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Author with id " + id + " not found");
            return;
        }

        System.out.println("Leave blank to keep current value");

        String firstName = ConsoleTools.askOptional(scanner, "first name (current: " + existing.get().getFirstName() + ")");
        String lastName = ConsoleTools.askOptional(scanner, "last name (current: " + existing.get().getLastName() + ")");
        String patronymic = ConsoleTools.askOptional(scanner, "patronymic (current: " + existing.get().getPatronymic() + ")");
        String description = ConsoleTools.askOptional(scanner, "description (current: " + existing.get().getDescription() + ")");
        String bankInfo = ConsoleTools.askOptional(scanner, "bank info (current: " + existing.get().getBankInfo() + ")");

        Author author = new Author(
                id,
                firstName != null ? firstName : existing.get().getFirstName(),
                lastName != null ? lastName : existing.get().getLastName(),
                patronymic != null ? patronymic : existing.get().getPatronymic(),
                description != null ? description : existing.get().getDescription(),
                bankInfo != null ? bankInfo : existing.get().getBankInfo()
        );

        boolean updated = authorDAO.update(author);
        if (updated) {
            System.out.println("Author updated successfully");
        } else {
            System.out.println("Failed to update author");
        }
    }

    public void Delete() throws SQLException {
        System.out.print("Enter author ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Author> existing = authorDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Author with id " + id + " not found");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean deleted = authorDAO.delete(id);
            if (deleted) {
                System.out.println("Author deleted successfully");
            } else {
                System.out.println("Failed to delete author");
            }
        } else {
            System.out.println("Deletion cancelled");
        }
    }

    public void ReadAll() throws SQLException {
        List<Author> authors = authorDAO.findAll();
        if (authors.isEmpty()) {
            System.out.println("No authors found");
        } else {
            System.out.println("\n=== All Authors ===");
            for (Author author : authors) {
                System.out.println(author);
            }
            System.out.println("Total: " + authors.size() + " author(s)");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Author> authors = authorDAO.findAll();
        if (authors.isEmpty()) {
            System.out.println("No authors found");
        } else {
            for (Author author : authors) {
                System.out.println(author);
            }
        }
    }
}
