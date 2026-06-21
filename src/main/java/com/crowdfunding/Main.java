package com.crowdfunding;

import com.crowdfunding.db.SchemaInitializer;
import com.crowdfunding.service.*;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private final static Scanner scanner = new Scanner(System.in);
    private final static AuthorService authorService = new AuthorService(scanner);
    private final static ProjectService projectService = new ProjectService(scanner);
    private final static RewardService rewardService = new RewardService(scanner);
    private final static MilestoneService milestoneService = new MilestoneService(scanner);
    private final static SponsorService sponsorService = new SponsorService(scanner);
    private final static SupportingService supportingService = new SupportingService(scanner);
    private final static BusinessQueriesService businessQueriesService = new BusinessQueriesService(scanner);

    public static void main(String[] args) {
        System.out.println("=== JDBC Crowdfunding (Java 21 + PostgreSQL 17 + HikariCP) ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("Database ready.");
        } catch (SQLException e) {
            System.err.println("Error at start: " + e.getMessage());
            return;
        }

        boolean running = true;

        while (running) {
            System.out.print("""
                    \n[1] CRUD
                    [2] Business Queries
                    [3] Show...
                    [0] Exit
                    >""");

            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu();
                    case "2" -> runBusinessMenu();
                    case "3" -> ShowMenu();
                    case "0" -> running = false;
                    default -> System.out.println("invalid choice");
                }
            } catch (SQLException e) {
                System.err.println("SQL error: " + e.getMessage());
            }
        }
    }

    private static void runCrudMenu() throws SQLException {
        while (true) {
            System.out.print("""
                    \n[1] Create
                    [2] Read
                    [3] Update
                    [4] Delete
                    [0] Exit
                    >""");

            switch (scanner.nextLine().trim()) {
                case "1" -> CreateMenu();
                case "2" -> ReadMenu();
                case "3" -> UpdateMenu();
                case "4" -> DeleteMenu();
                case "0" -> {
                    return;
                }
                default -> System.out.println("invalid choice");
            }
        }
    }

    private static void CreateMenu() throws SQLException {
        System.out.print("Create New ...\n" + entitiesList + "> ");

        switch (scanner.nextLine().trim()) {
            case "1" -> authorService.Create();
            case "2" -> projectService.Create();
            case "3" -> rewardService.Create();
            case "4" -> milestoneService.Create();
            case "5" -> sponsorService.Create();
            case "6" -> supportingService.Create();
            default -> System.out.println("invalid choice");
        }
    }

    private static void ReadMenu() throws SQLException {
        System.out.print("Read ...\n" + entitiesList + "> ");

        switch (scanner.nextLine().trim()) {
            case "1" -> authorService.Read();
            case "2" -> projectService.Read();
            case "3" -> rewardService.Read();
            case "4" -> milestoneService.Read();
            case "5" -> sponsorService.Read();
            case "6" -> supportingService.Read();
            default -> System.out.println("invalid choice");
        }
    }

    private static void UpdateMenu() throws SQLException {
        System.out.print("Update ...\n" + entitiesList + "> ");

        switch (scanner.nextLine().trim()) {
            case "1" -> authorService.Update();
            case "2" -> projectService.Update();
            case "3" -> rewardService.Update();
            case "4" -> milestoneService.Update();
            case "5" -> sponsorService.Update();
            case "6" -> supportingService.Update();
            default -> System.out.println("invalid choice");
        }
    }

    private static void DeleteMenu() throws SQLException {
        System.out.print("Delete ...\n" + entitiesList + "> ");

        switch (scanner.nextLine().trim()) {
            case "1" -> authorService.Delete();
            case "2" -> projectService.Delete();
            case "3" -> rewardService.Delete();
            case "4" -> milestoneService.Delete();
            case "5" -> sponsorService.Delete();
            case "6" -> supportingService.Delete();
            default -> System.out.println("invalid choice");
        }
    }

    private static void runBusinessMenu() throws SQLException{
        System.out.print("""
                \n[1] Top 3 supporters of all projects
                [2] Top 3 most expensive projects (biggest target sum)
                [3] Poorly sponsored projects (<25% collected sum)
                [4] Most successful authors by finished projects
                [5] 3 projects from top and bottom by percent of collected sum from target
                >""");

        switch (scanner.nextLine().trim()) {
            case "1" -> businessQueriesService.TopSupporters();
            case "2" -> businessQueriesService.MostExpensive();
            case "3" -> businessQueriesService.PoorlySponsored();
            case "4" -> businessQueriesService.MostSuccessfulAuthors();
            case "5" -> businessQueriesService.LoadingProjects();
            default -> System.out.println("invalid choice");
        }
    }

    private static void ShowMenu() throws SQLException {
        System.out.print("""
                \n[1] Everything
                [2] All Authors
                [3] All Projects
                [4] All Rewards
                [5] All Milestones
                [6] All Sponsors
                [7] All Donations (Supporting)
                >""");

        switch (scanner.nextLine().trim()) {
            case "1" -> ShowEverything();
            case "2" -> authorService.ReadAll();
            case "3" -> projectService.ReadAll();
            case "4" -> rewardService.ReadAll();
            case "5" -> milestoneService.ReadAll();
            case "6" -> sponsorService.ReadAll();
            case "7" -> supportingService.ReadAll();
            default -> System.out.println("invalid choice");
        }
    }

    private static void ShowEverything() throws SQLException {
        System.out.println("\n=== AUTHORS ===");
        authorService.ReadAllPlain();

        System.out.println("\n=== PROJECTS ===");
        projectService.ReadAllPlain();

        System.out.println("\n=== REWARDS ===");
        rewardService.ReadAllPlain();

        System.out.println("\n=== MILESTONES ===");
        milestoneService.ReadAllPlain();

        System.out.println("\n=== SPONSORS ===");
        sponsorService.ReadAllPlain();

        System.out.println("\n=== DONATIONS ===");
        supportingService.ReadAllPlain();
    }

    private static final String entitiesList = """
            [1] Author
            [2] Project
            [3] Reward
            [4] Milestone
            [5] Sponsor
            [6] Donation (Supporting)
            """;
}
