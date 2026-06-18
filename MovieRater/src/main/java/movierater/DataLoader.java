package movierater;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Reads movie_habits.csv and inserts its data into the three database tables.
 * Uses INSERT OR IGNORE so it is safe to run more than once without
 * creating duplicate rows.
 */
public class DataLoader {

    private static final String CSV_PATH = "data/movie_habits.csv";

    public static void loadCSV() {
        String insertUser  = "INSERT OR IGNORE INTO User (UserID, Age) VALUES (?, ?)";
        String insertMovie = "INSERT OR IGNORE INTO Movie (MovieID, Title, ReleaseYear, Director, Genre) VALUES (?, ?, ?, ?, ?)";
        String insertHabit = "INSERT OR IGNORE INTO ViewingHabit (UserID, MovieID, MinutesWatched) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             BufferedReader br = new BufferedReader(new FileReader(CSV_PATH))) {

            // Turn off auto-commit for faster bulk insert
            conn.setAutoCommit(false);

            PreparedStatement psUser  = conn.prepareStatement(insertUser);
            PreparedStatement psMovie = conn.prepareStatement(insertMovie);
            PreparedStatement psHabit = conn.prepareStatement(insertHabit);

            String line;
            boolean firstLine = true;
            int rowsLoaded = 0;

            while ((line = br.readLine()) != null) {
                // Skip header row
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // CSV columns: UserID,Age,MovieID,Title,ReleaseYear,Director,Genre,MinutesWatched
                String[] parts = line.split(",", 8);
                if (parts.length < 8) continue;

                int    userID         = Integer.parseInt(parts[0].trim());
                int    age            = Integer.parseInt(parts[1].trim());
                int    movieID        = Integer.parseInt(parts[2].trim());
                String title          = parts[3].trim();
                int    releaseYear    = Integer.parseInt(parts[4].trim());
                String director       = parts[5].trim();
                String genre          = parts[6].trim();
                int    minutesWatched = Integer.parseInt(parts[7].trim());

                // Insert User (ignored if already present)
                psUser.setInt(1, userID);
                psUser.setInt(2, age);
                psUser.executeUpdate();

                // Insert Movie (ignored if already present)
                psMovie.setInt(1, movieID);
                psMovie.setString(2, title);
                psMovie.setInt(3, releaseYear);
                psMovie.setString(4, director);
                psMovie.setString(5, genre);
                psMovie.executeUpdate();

                // Insert ViewingHabit
                psHabit.setInt(1, userID);
                psHabit.setInt(2, movieID);
                psHabit.setInt(3, minutesWatched);
                psHabit.executeUpdate();

                rowsLoaded++;
            }

            conn.commit();
            System.out.println("[Loader] CSV imported successfully. Rows processed: " + rowsLoaded);

        } catch (IOException e) {
            System.err.println("[Loader] Could not read CSV file: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[Loader] Database error while loading CSV: " + e.getMessage());
        }
    }
}
