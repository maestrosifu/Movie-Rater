# MovieRater

A command-line Java application that manages movie viewing habit data using SQLite.

## Project Structure

```
MovieRater/
├── src/main/java/movierater/
│   ├── Main.java             # Entry point & interactive menu
│   ├── DatabaseManager.java  # DB connection & table creation
│   ├── DataLoader.java       # CSV importer
│   └── MovieRaterApp.java    # All 9 functionalities
├── data/
│   └── movie_habits.csv      # Source dataset (203 rows, 100 users, 10 movies)
├── lib/
│   ├── sqlite-jdbc.jar       # SQLite JDBC driver (Xerial)
│   ├── slf4j-api.jar         # Required by sqlite-jdbc
│   └── slf4j-nop.jar         # SLF4J no-op logger
├── out/classes/              # Compiled .class files (generated)
├── movierater.db             # SQLite database (generated on first run)
└── README.md
```

## Requirements

- Java 17 or higher (JRE to run, JDK to compile)
- The three JARs in `/lib` (already included)

## How to Compile

From the project root directory:

```bash
mkdir -p out/classes
javac -cp lib/sqlite-jdbc.jar -d out/classes src/main/java/movierater/*.java
```

## How to Run

From the project root directory:

```bash
java -cp "out/classes:lib/sqlite-jdbc.jar:lib/slf4j-api.jar:lib/slf4j-nop.jar" movierater.Main
```

> **Windows users:** replace `:` with `;` in the classpath:
> ```
> java -cp "out/classes;lib/sqlite-jdbc.jar;lib/slf4j-api.jar;lib/slf4j-nop.jar" movierater.Main
> ```

On first launch the application will:
1. Create `movierater.db` (SQLite database with 3 tables)
2. Import all 203 rows from `data/movie_habits.csv`
3. Display the interactive menu

## Functionalities

| Option | Description |
|--------|-------------|
| 1 | Add a new user (provide UserID and age) |
| 2 | View all viewing habits for a given user |
| 3 | Change the title of a movie by its MovieID |
| 4 | Delete a specific row from the ViewingHabit table |
| 5 | Display the mean age of all users (calculated in SQL) |
| 6 | Show how many users watched a specific movie |
| 7 | Display the total minutes watched by all users (calculated in SQL) |
| 8 | Show how many users have watched more than one movie (calculated in SQL) |
| 9 | Add an `Email` (TEXT) column to the User table |
| 10 | List all users with their ID and age |
| 11 | List all users with their email address |
| 12 | Set or update the email address of a specific user |
| 0 | Exit |

## Database Schema

```
User            ViewingHabit           Movie
-----------     ----------------       ---------------
UserID (PK)  ── UserID (FK)     ──     MovieID (PK)
Age             MovieID (FK)    ──┘    Title
Email*          MinutesWatched         ReleaseYear
                                       Director
                                       Genre
```
*Email column is added by selecting option 9.

## Dataset

- **100 users** (UserID 1–100), ages 19–46
- **10 movies** (MovieID 1–10): The Shawshank Redemption, The Godfather, The Dark Knight, Inception, The Matrix, Interstellar, LOTR: Fellowship of the Ring, Pulp Fiction, Fight Club, Forrest Gump
- **203 viewing records** — most users have watched 2 movies; `MinutesWatched` may be less than the full runtime if the user did not finish the film
