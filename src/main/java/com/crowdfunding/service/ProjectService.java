package com.crowdfunding.service;

import com.crowdfunding.dao.ProjectDAO;
import com.crowdfunding.dao.SupportingDAO;
import com.crowdfunding.model.Project;
import com.crowdfunding.util.ConsoleTools;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ProjectService {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final SupportingDAO supportingDAO = new SupportingDAO();
    private final Scanner scanner;

    public ProjectService(Scanner scanner) {
        this.scanner = scanner;
    }

    public void Create() throws SQLException {
        System.out.println("Enter info for new Project:");

        Project project = new Project(
                ConsoleTools.ask(scanner, "name"),
                Double.parseDouble(ConsoleTools.ask(scanner, "target sum")),
                ConsoleTools.ask(scanner, "description"),
                LocalDateTime.now(),
                LocalDateTime.parse(ConsoleTools.ask(scanner, "closing date (YYYY-MM-DDTHH:MM:SS)")),
                ConsoleTools.ask(scanner, "business plan"),
                Project.Status.collecting,
                Integer.parseInt(ConsoleTools.ask(scanner, "author id"))
        );

        int id = projectDAO.insert(project);
        System.out.println("New project created with id: " + id);
    }

    public void Read() throws SQLException {
        System.out.print("Enter project ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Project> project = projectDAO.findById(id);
        if (project.isPresent()) {
            double collected = supportingDAO.getTotalAmountByProject(id);
            System.out.println(project.get());
            System.out.printf("collected sum: %.2f%n", collected);
        } else {
            System.out.println("Project with id " + id + " not found");
        }
    }

    public void Update() throws SQLException {
        System.out.print("Enter project ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Project> existing = projectDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Project with id " + id + " not found");
            return;
        }

        System.out.println("Leave blank to keep current value");

        String name = ConsoleTools.askOptional(scanner, "name (current: " + existing.get().getName() + ")");
        String targetSum = ConsoleTools.askOptional(scanner, "target sum (current: " + existing.get().getTarget_sum() + ")");
        String description = ConsoleTools.askOptional(scanner, "description (current: " + existing.get().getDescription() + ")");
        String closingDate = ConsoleTools.askOptional(scanner, "closing date (current: " + existing.get().getDate_closing() + ")");
        String businessPlan = ConsoleTools.askOptional(scanner, "business plan (current: " + existing.get().getBusiness_plan() + ")");
        String status = ConsoleTools.askOptional(scanner, "status (current: " + existing.get().getStatus() + ")");
        String authorId = ConsoleTools.askOptional(scanner, "author id (current: " + existing.get().getAuthor_id() + ")");

        Project project = new Project(
                id,
                name != null ? name : existing.get().getName(),
                targetSum != null ? Double.parseDouble(targetSum) : existing.get().getTarget_sum(),
                description != null ? description : existing.get().getDescription(),
                existing.get().getDate_creation(),
                closingDate != null ? LocalDateTime.parse(closingDate) : existing.get().getDate_closing(),
                businessPlan != null ? businessPlan : existing.get().getBusiness_plan(),
                status != null ? Project.Status.fromString(status) : existing.get().getStatus(),
                authorId != null ? Integer.parseInt(authorId) : existing.get().getAuthor_id()
        );

        boolean updated = projectDAO.update(project);
        if (updated) {
            System.out.println("Project updated successfully");
        } else {
            System.out.println("Failed to update project");
        }
    }

    public void Delete() throws SQLException {
        System.out.print("Enter project ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Optional<Project> existing = projectDAO.findById(id);
        if (existing.isEmpty()) {
            System.out.println("Project with id " + id + " not found");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            boolean deleted = projectDAO.delete(id);
            if (deleted) {
                System.out.println("Project deleted successfully");
            } else {
                System.out.println("Failed to delete project");
            }
        } else {
            System.out.println("Deletion cancelled");
        }
    }

    public void ReadAll() throws SQLException {
        List<Project> projects = projectDAO.findAll();
        if (projects.isEmpty()) {
            System.out.println("No projects found");
        } else {
            System.out.println("\n=== All Projects ===");
            for (Project project : projects) {
                double collected = supportingDAO.getTotalAmountByProject(project.getId());
                System.out.println(project);
                System.out.printf("collected sum: %.2f%n", collected);
            }
            System.out.println("Total: " + projects.size() + " project(s)");
        }
    }

    public void ReadAllPlain() throws SQLException {
        List<Project> projects = projectDAO.findAll();
        if (projects.isEmpty()) {
            System.out.println("No projects found");
        } else {
            for (Project project : projects) {
                double collected = supportingDAO.getTotalAmountByProject(project.getId());
                System.out.println(project);
                System.out.printf("collected sum: %.2f%n", collected);
            }
        }
    }
}