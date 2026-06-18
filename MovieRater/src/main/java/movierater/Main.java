package movierater;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Entry point for the MovieRater command line application.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("         Welcome to MovieRater             ");
        System.out.println("===========================================");

        // Set up the database schema
        DatabaseManager.initializeDatabase();

        // Import CSV data
        DataLoader.loadCSV();

        System.out.println();

        // Show interactive menu
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1 -> handleAddUser(scanner);
                case 2 -> handleViewingHabits(scanner);
                case 3 -> handleUpdateTitle(scanner);
                case 4 -> handleDeleteHabit(scanner);
                case 5 -> MovieRaterApp.getMeanAge();
                case 6 -> handleUsersWhoWatchedMovie(scanner);
                case 7 -> MovieRaterApp.getTotalMinutesWatched();
                case 8 -> MovieRaterApp.getUsersWithMoreThanOneMovie();
                case 9  -> MovieRaterApp.addEmailColumn();
                case 10 -> MovieRaterApp.listUsers();
                case 11 -> MovieRaterApp.listEmails();
                case 12 -> handleUpdateEmail(scanner);
                case 0 -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 0-9.");
            }

            System.out.println();
        }

        scanner.close();
    }


    private static void printMenu() {
        System.out.println("-------------------------------------------");
        System.out.println("  MENU");
        System.out.println("-------------------------------------------");
        System.out.println("  1. Add a new user");
        System.out.println("  2. View habits for a user");
        System.out.println("  3. Change a movie title");
        System.out.println("  4. Delete a viewing habit record");
        System.out.println("  5. Mean age of all users");
        System.out.println("  6. Users who watched a specific movie");
        System.out.println("  7. Total minutes watched by all users");
        System.out.println("  8. Users who watched more than one movie");
        System.out.println("  9. Add Email column to User table");
        System.out.println(" 10. List all users");
        System.out.println(" 11. List all users with their email");
        System.out.println(" 12. Set/update email for a user");
        System.out.println("  0. Exit");
        System.out.println("-------------------------------------------");
    }


    private static void handleAddUser(Scanner scanner) {
        int id  = readInt(scanner, "Enter new UserID: ");
        int age = readInt(scanner, "Enter user age: ");
        MovieRaterApp.addUser(id, age);
    }

    private static void handleViewingHabits(Scanner scanner) {
        System.out.println("Available users:");
        MovieRaterApp.listUsers();
        int id = readInt(scanner, "Enter UserID: ");
        MovieRaterApp.getViewingHabitsForUser(id);
    }

    private static void handleUpdateTitle(Scanner scanner) {
        System.out.println("Available movies:");
        MovieRaterApp.listMovies();
        int    id       = readInt(scanner, "Enter MovieID to update: ");
        String newTitle = readString(scanner, "Enter new title: ");
        MovieRaterApp.updateMovieTitle(id, newTitle);
    }

    private static void handleDeleteHabit(Scanner scanner) {
        System.out.println("Available users:");
        MovieRaterApp.listUsers();
        int userID  = readInt(scanner, "Enter UserID: ");
        System.out.println("Available movies:");
        MovieRaterApp.listMovies();
        int movieID = readInt(scanner, "Enter MovieID: ");
        MovieRaterApp.deleteViewingHabit(userID, movieID);
    }

    private static void handleUpdateEmail(Scanner scanner) {
        System.out.println("Available users:");
        MovieRaterApp.listUsers();
        int    userID = readInt(scanner, "Enter UserID: ");
        String email  = readString(scanner, "Enter email address: ");
        MovieRaterApp.updateEmail(userID, email);
    }

    private static void handleUsersWhoWatchedMovie(Scanner scanner) {
        System.out.println("Available movies:");
        MovieRaterApp.listMovies();
        int movieID = readInt(scanner, "Enter MovieID: ");
        MovieRaterApp.getUsersWhoWatchedMovie(movieID);
    }


    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // consume newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid integer.");
                scanner.nextLine(); // discard bad input
            }
        }
    }

    private static String readString(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
