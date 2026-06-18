package movierater;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**

 * All other classes get through this class.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:movierater.db";

    /**
     * Opens and returns a connection to the SQLite database.
     * The caller is responsible for closing the connection.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found.", e);
        }
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Creates the three tables (User, Movie, ViewingHabit) if they do not exist yet.
     * Safe to call multiple times and uses CREATE TABLE IF NOT EXISTS.
     */
    public static void initializeDatabase() {
        String createUser = """
                CREATE TABLE IF NOT EXISTS User (
                    UserID   INTEGER PRIMARY KEY,
                    Age      INTEGER NOT NULL
                );
                """;

        String createMovie = """
                CREATE TABLE IF NOT EXISTS Movie (
                    MovieID     INTEGER PRIMARY KEY,
                    Title       TEXT    NOT NULL,
                    ReleaseYear INTEGER NOT NULL,
                    Director    TEXT    NOT NULL,
                    Genre       TEXT    NOT NULL
                );
                """;

        String createViewingHabit = """
                CREATE TABLE IF NOT EXISTS ViewingHabit (
                    UserID         INTEGER NOT NULL,
                    MovieID        INTEGER NOT NULL,
                    MinutesWatched INTEGER NOT NULL,
                    PRIMARY KEY (UserID, MovieID),
                    FOREIGN KEY (UserID)  REFERENCES User(UserID),
                    FOREIGN KEY (MovieID) REFERENCES Movie(MovieID)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUser);
            stmt.execute(createMovie);
            stmt.execute(createViewingHabit);
            System.out.println("[DB] Tables created (or already exist).");

        } catch (SQLException e) {
            System.err.println("[DB] Error initializing database: " + e.getMessage());
        }
    }
}
