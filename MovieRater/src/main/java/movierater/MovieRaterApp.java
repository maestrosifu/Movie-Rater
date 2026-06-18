package movierater;

import java.sql.*;

/**
 * All calculations (mean, totals, counts) are performed in SQL, not in Java.
 */
public class MovieRaterApp {


    public static void listUsers() {
        String sql = "SELECT UserID, Age FROM User ORDER BY UserID";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println();
            System.out.println("  ID    Age");
            System.out.println("  " + "-".repeat(15));
            while (rs.next()) {
                System.out.printf("  %-5d %d%n",
                        rs.getInt("UserID"),
                        rs.getInt("Age"));
            }
            System.out.println();

        } catch (SQLException e) {
            System.err.println("Error listing users: " + e.getMessage());
        }
    }


    public static void listMovies() {
        String sql = "SELECT MovieID, Title, Genre, Director, ReleaseYear FROM Movie ORDER BY MovieID";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println();
            System.out.println("  ID  Title                                                Genre     Director                  Year");
            System.out.println("  " + "-".repeat(98));
            while (rs.next()) {
                System.out.printf("  %-3d %-52s %-9s %-25s %d%n",
                        rs.getInt("MovieID"),
                        rs.getString("Title"),
                        rs.getString("Genre"),
                        rs.getString("Director"),
                        rs.getInt("ReleaseYear"));
            }
            System.out.println();

        } catch (SQLException e) {
            System.err.println("Error listing movies: " + e.getMessage());
        }
    }


    public static void addUser(int userID, int age) {
        String sql = "INSERT INTO User (UserID, Age) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userID);
            ps.setInt(2, age);
            ps.executeUpdate();
            System.out.println("User " + userID + " (age " + age + ") added successfully.");

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint")) {
                System.out.println("User with ID " + userID + " already exists.");
            } else {
                System.err.println("Error adding user: " + e.getMessage());
            }
        }
    }


    public static void getViewingHabitsForUser(int userID) {
        String sql = """
                SELECT m.Title, m.Genre, m.Director, m.ReleaseYear, vh.MinutesWatched
                FROM ViewingHabit vh
                JOIN Movie m ON vh.MovieID = m.MovieID
                WHERE vh.UserID = ?
                ORDER BY m.Title;
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userID);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            System.out.println("\n--- Viewing habits for User " + userID + " ---");
            System.out.printf("%-52s %-10s %-25s %-6s %s%n",
                    "Title", "Genre", "Director", "Year", "Minutes Watched");
            System.out.println("-".repeat(110));

            while (rs.next()) {
                found = true;
                System.out.printf("%-52s %-10s %-25s %-6d %d%n",
                        rs.getString("Title"),
                        rs.getString("Genre"),
                        rs.getString("Director"),
                        rs.getInt("ReleaseYear"),
                        rs.getInt("MinutesWatched"));
            }

            if (!found) {
                System.out.println("No viewing habits found for User " + userID + ".");
            }

        } catch (SQLException e) {
            System.err.println("Error fetching viewing habits: " + e.getMessage());
        }
    }


    public static void updateMovieTitle(int movieID, String newTitle) {
        String sql = "UPDATE Movie SET Title = ? WHERE MovieID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newTitle);
            ps.setInt(2, movieID);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Movie " + movieID + " title updated to: \"" + newTitle + "\"");
            } else {
                System.out.println("No movie found with ID " + movieID + ".");
            }

        } catch (SQLException e) {
            System.err.println("Error updating movie title: " + e.getMessage());
        }
    }


    public static void deleteViewingHabit(int userID, int movieID) {
        String sql = "DELETE FROM ViewingHabit WHERE UserID = ? AND MovieID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userID);
            ps.setInt(2, movieID);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Viewing habit deleted (UserID=" + userID + ", MovieID=" + movieID + ").");
            } else {
                System.out.println("No matching record found to delete.");
            }

        } catch (SQLException e) {
            System.err.println("Error deleting record: " + e.getMessage());
        }
    }


    public static void getMeanAge() {
        String sql = "SELECT AVG(Age) AS MeanAge FROM User";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.printf("Mean age of all users: %.2f years%n", rs.getDouble("MeanAge"));
            }

        } catch (SQLException e) {
            System.err.println("Error calculating mean age: " + e.getMessage());
        }
    }


    public static void getUsersWhoWatchedMovie(int movieID) {
        String sql = """
                SELECT m.Title, COUNT(vh.UserID) AS TotalUsers
                FROM ViewingHabit vh
                JOIN Movie m ON vh.MovieID = m.MovieID
                WHERE vh.MovieID = ?
                GROUP BY vh.MovieID;
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, movieID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Users who watched \"" + rs.getString("Title") + "\": "
                        + rs.getInt("TotalUsers"));
            } else {
                System.out.println("No data found for MovieID " + movieID + ".");
            }

        } catch (SQLException e) {
            System.err.println("Error counting users: " + e.getMessage());
        }
    }


    public static void getTotalMinutesWatched() {
        String sql = "SELECT SUM(MinutesWatched) AS TotalMinutes FROM ViewingHabit";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("Total minutes watched by all users: " + rs.getLong("TotalMinutes"));
            }

        } catch (SQLException e) {
            System.err.println("Error calculating total minutes: " + e.getMessage());
        }
    }


    public static void getUsersWithMoreThanOneMovie() {
        String sql = """
                SELECT COUNT(*) AS TotalUsers
                FROM (
                    SELECT UserID
                    FROM ViewingHabit
                    GROUP BY UserID
                    HAVING COUNT(MovieID) > 1
                );
                """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                System.out.println("Users who watched more than one movie: " + rs.getInt("TotalUsers"));
            }

        } catch (SQLException e) {
            System.err.println("Error counting users: " + e.getMessage());
        }
    }


    public static void addEmailColumn() {
        String sql = "ALTER TABLE User ADD COLUMN Email TEXT";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("Column 'Email' (TEXT) added to the User table successfully.");

        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate column name")) {
                System.out.println("Column 'Email' already exists in the User table.");
            } else {
                System.err.println("Error adding Email column: " + e.getMessage());
            }
        }
    }


    public static void listEmails() {
        String sql = "SELECT UserID, Age, Email FROM User ORDER BY UserID";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println();
            System.out.printf("  %-6s %-5s %s%n", "ID", "Age", "Email");
            System.out.println("  " + "-".repeat(40));
            while (rs.next()) {
                String email = rs.getString("Email");
                System.out.printf("  %-6d %-5d %s%n",
                        rs.getInt("UserID"),
                        rs.getInt("Age"),
                        email != null ? email : "(no email set)");
            }
            System.out.println();

        } catch (SQLException e) {
            if (e.getMessage().contains("no such column")) {
                System.out.println("The Email column does not exist yet. Run option 9 first.");
            } else {
                System.err.println("Error listing emails: " + e.getMessage());
            }
        }
    }


    public static void updateEmail(int userID, String email) {
        String sql = "UPDATE User SET Email = ? WHERE UserID = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setInt(2, userID);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Email updated for User " + userID + ": " + email);
            } else {
                System.out.println("No user found with ID " + userID + ".");
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("no such column")) {
                System.out.println("The Email column does not exist yet. Run option 9 first.");
            } else {
                System.err.println("Error updating email: " + e.getMessage());
            }
        }
    }
}
