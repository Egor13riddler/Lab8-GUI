package ServerManagers;

import Database.DatabaseManager;
import Managers.CollectionManager;
import MovieValidation.ValidationException;
import Model.Movie;
import Model.Person;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.*;
import java.util.logging.Logger;

/**
 * Manages the collection of Movie objects.
 * Handles all core operations including adding, removing, filtering,
 * and executing file I/O operations (saving and loading).
 */
public class ServerCollectionManager{

    private final Set<Movie> myMovies;
    private final DatabaseManager databaseManager;
    private final LocalDateTime initializationDate;
    private long currentId = 0L;
    private volatile long lastUpdateTimestamp = System.currentTimeMillis();

    public long getLastUpdateTimestamp() {
        return lastUpdateTimestamp;
    }

    private static final Logger logger = Logger.getLogger(ServerCollectionManager.class.getName());

    /**
     * Constructs a new CollectionManager.
     *
     * @param databaseManager The environmental variable path to the CSV file used for storage.
     */
    public ServerCollectionManager(DatabaseManager databaseManager) {
        initializationDate = LocalDateTime.now();
        this.databaseManager = databaseManager;
        Set<Movie> loadedMovies = databaseManager.loadCollection();
        this.myMovies = Collections.synchronizedSet(new LinkedHashSet<>(loadedMovies));

    }

    public Long generateUniqueId() {
        return ++currentId;
    }

    /**
     * Loads the movie collection from the CSV file specified at initialization.
     * Corrupted lines or formatting errors are skipped and logged to the console.
     */
//    public void load() {
//        File file = new File(filePath);
//        if (!file.exists()) {
//            logger.warning("File not found. Starting with an empty collection.");
//            syncIdCounter();
//            return;
//        }
//
//        processFile(file);
//        syncIdCounter();
//    }

//    private void processFile(File file) {
//        try (Scanner fileScanner = new Scanner(new FileReader(file))) {
//            int count = 0;
//            while (fileScanner.hasNextLine()) {
//                String line = fileScanner.nextLine();
//                count++;
//                parseANDaddMovie(line, count);
//            }
//            logger.info("Successfully loaded " + myMovies.size() + " out of " + count + " movies.");
//        } catch (FileNotFoundException fnfe) {
//            logger.severe("Error reading the file: " + fnfe.getMessage());
//        }
//    }

//    private void parseANDaddMovie(String line, int lineNumber) {
//        try {
//            Movie movie = Movie.fromCSV(line);
//            myMovies.add(movie);
//        } catch (ValidationException | ArrayIndexOutOfBoundsException iae) {
//            logger.info("Skipped line " + lineNumber + ": " + iae.getMessage());
//        }
//    }

    private void syncIdCounter() {
        currentId = myMovies.stream().mapToLong(Movie::getId).max().orElse(0L);
    }

//    /**
//     * Saves the current movie collection back to the CSV file.
//     *
//     * @throws IOException If an I/O error occurs during the writing process.
//     */
//    public void save() throws IOException {
//        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
//            for (Movie movie : myMovies) {
//
//                String line = movie.toCSV() + "\n";
//
//                byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
//
//                bos.write(bytes);
//            }
//        }
//    }

    /**
     * Adds a new movie to the collection.
     *
     * @param movie The movie to add.
     */
    public boolean add(Movie movie, int ownerId) {
        boolean isSaved = databaseManager.insertMovie(movie, ownerId);

        if (isSaved) {
            myMovies.add(movie);
            lastUpdateTimestamp = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    /**
     * Prints metadata about the collection, including its type,
     * initialization date, and current number of elements.
     *
     * @return String containing all info on the Movie collection.
     */
    public String info() {
        return "Type of collection used: " + myMovies.getClass().getSimpleName() + "\n" +
                "Initialization date: " + initializationDate.toString() + "\n" +
                "Current size of collection: " + myMovies.size();
    }

    /**
     * Clears the entire collection and resets the global passport ID registry.
     */
    public int clear(int ownerId, String username) {
        int deletedFromDbCount = databaseManager.clearUserMovies(ownerId);
        if (deletedFromDbCount > 0) {
            synchronized (myMovies) {
                myMovies.removeIf(m -> m.getOwner().equals(username));
                lastUpdateTimestamp = System.currentTimeMillis();
            }
        }
        return deletedFromDbCount;
    }

    /**
     * Prints the string representation for every movie currently in the collection.
     */
    public List<Movie> show() {
        synchronized (myMovies) {
            return myMovies.stream().sorted(Comparator.comparing(Movie::getName)).toList();
        }
    }

    /**
     * Removes a specific movie from the collection and frees its associated passport ID.
     *
     * @param movie The movie object to remove.
     */
    @Deprecated
    public void remove(Movie movie) {
        myMovies.remove(movie);
    }

    public boolean removeById(long id, int requesterId) {
        boolean isDeleted = databaseManager.deleteMovie(id, requesterId);
        if (isDeleted) {
            synchronized (myMovies) {
                Movie theMovie = findById(id);
                if (theMovie != null) {
                    myMovies.remove(theMovie);
                    lastUpdateTimestamp = System.currentTimeMillis();
                }
            }
            return true;
        }
        return false;
    }


    public boolean checkId(long id) {
        return findById(id) != null;
    }

    public boolean update(Movie updatedMovie, int ownerId) {
        boolean isUpdatedInDb = databaseManager.updateMovie(updatedMovie, ownerId);
        if (isUpdatedInDb) {
            synchronized (myMovies) {
                Movie oldVersion = findById(updatedMovie.getId());
                if (oldVersion != null) {
                    updatedMovie.setCreationDate(oldVersion.getCreationDate());
                    myMovies.remove(oldVersion);
                    myMovies.add(updatedMovie);
                    lastUpdateTimestamp = System.currentTimeMillis();
                }
            }
            return true;
        }
        return false;
    }

    public boolean checkAccess(long id, String username) {
        synchronized (myMovies) {
            Movie m = findById(id);
            return m != null && m.getOwner().equals(username);
        }
    }

    /**
     * Updates the movie, maintaining the original ID.
     *
     * @param id    The ID of the movie being updated.
     * @param movie The new movie object containing the updated data.
     */
    @Deprecated
    public void updateId(long id, Movie movie) {
        myMovies.removeIf((Movie m) -> Objects.equals(m.getId(), id));
        myMovies.add(movie);
    }

    /**
     * Finds and prints the movie with the lowest Oscar count.
     *
     * @return Smallest Movie in the collection or null if collection is empty.
     */
    public Movie minByOscarsCount() {
        synchronized (myMovies) {
            return myMovies.stream().min(Comparator.comparingInt(Movie::getOscarsCount)).orElse(null);
        }
    }

    /**
     * Adds a movie to the collection only if its natural order (Oscar count)
     * is strictly less than the current smallest movie in the collection.
     *
     * @param movie The movie to evaluate and potentially add.
     * @return True if the movie was added, false otherwise.
     */
    public boolean addIfMin(Movie movie, int ownerId) {
        synchronized (myMovies) {
            Optional<Movie> minMovie = myMovies.stream().min(Movie::compareTo);
            if (minMovie.isEmpty() || movie.compareTo(minMovie.get()) < 0) {
                return add(movie, ownerId);
            }
        }
        return false;
    }

    /**
     * Removes all movies from the collection that are strictly greater than the provided movie.
     * Automatically frees up the passport IDs of the removed movies.
     *
     * @param movieSubject The baseline movie for comparison.
     * @return The total number of elements removed.
     */
    public int removeGreater(Movie movieSubject, int ownerId, String username) {
        int deletedCount = databaseManager.removeGreater(movieSubject, ownerId);
        if (deletedCount > 0) {
            synchronized (myMovies) {
                myMovies.removeIf(m -> m.compareTo(movieSubject) > 0 && m.getOwner().equals(username));
                lastUpdateTimestamp = System.currentTimeMillis();
            }
        }
        return deletedCount;
    }

    /**
     * Removes all movies from the collection that are strictly less than the provided movie.
     * Automatically frees up the passport IDs of the removed movies.
     *
     * @param movieSubject The baseline movie for comparison.
     * @return The total number of elements removed.
     */
    public int removeLower(Movie movieSubject, int ownerId, String username) {
        int deletedCount = databaseManager.removeLower(movieSubject, ownerId);
        if (deletedCount > 0) {
            synchronized (myMovies) {
                myMovies.removeIf(m -> m.compareTo(movieSubject) < 0 && m.getOwner().equals(username));
                lastUpdateTimestamp = System.currentTimeMillis();
            }
        }
        return deletedCount;
    }

    /**
     * Filters the collection and prints only the movies whose names start with the specified substring.
     *
     * @param providedName The substring to check against movie names.
     * @return List of Movies starting with provided prefix.
     */
    public List<Movie> filterStartsWithName(String providedName) {
        synchronized (myMovies) {
            return myMovies.stream()
                    .filter(m -> m.getName().startsWith(providedName))
                    .toList();
        }
    }

    /**
     * Prints all movies in the collection sorted by their natural ascending order (Oscar count).
     *
     * @return List of Movies in ascending order.
     */
    public List<Movie> printAscending() {
        synchronized (myMovies) {
            return myMovies.stream().sorted(Movie::compareTo).toList();
        }
    }

    /**
     * @return True if the collection has zero elements, false otherwise.
     */
    @Deprecated(forRemoval = true)
    public boolean isEmptyCollection() {
        return myMovies.isEmpty();
    }

    /**
     * @return The formatted date and time when this manager was initialized.
     */
    public String getInitializationDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return initializationDate.format(formatter);
    }

    /**
     * @return The current number of movies in the collection.
     */
    public int getSize() {
        return myMovies.size();
    }

    /**
     * @return The simple class name of the underlying collection.
     */
    public String getCollectionType() {
        return myMovies.getClass().getSimpleName();
    }

    /**
     * Searches the collection for a movie matching the specified ID.
     *
     * @param id The ID to search for.
     * @return The matching Movie object, or null if not found.
     */
    private Movie findById(long id) {
        synchronized (myMovies) {
            return myMovies.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
        }
    }

}
