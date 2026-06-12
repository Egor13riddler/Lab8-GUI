package ServerManagers;

import Database.DatabaseManager;
import Model.Movie;
import network.*;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class RequestHandler {

    private final ServerCollectionManager collectionManager;
    private final DatabaseManager databaseManager;
    private final ConcurrentHashMap<String, Long> activeUsersMap = new ConcurrentHashMap<>();

    public RequestHandler(ServerCollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    public Response handle(Request request) {
        try {
            String command = request.getCommandName();
            String username = request.getUsername();
            String password = request.getPassword();

            if (command.equals("register")) {
                //here presumably
                if (!isValidPassword(password)) {
                    return new Response(ResponseStatus.ERROR,
                            "Password must be at least 8 chars, contain 1 uppercase, 1 digit, and 1 special character.");
                }

                boolean success = databaseManager.registerUser(username, password);
                if (success) return new Response(ResponseStatus.OK, "Registration successful!");
                else return new Response(ResponseStatus.ERROR, "Username is already taken.");
            }



            if (command.equals("login")) {
                boolean success = databaseManager.authenticateUser(username, password);
                if (success) return new Response(ResponseStatus.OK, "Login successful!");
                else return new Response(ResponseStatus.ERROR, "Wrong username or password.");
            }

            if (!databaseManager.authenticateUser(username, password)) {
                return new Response(ResponseStatus.ERROR, "Unauthorized access. Please login or register.");
            }

            activeUsersMap.put(username, System.currentTimeMillis());

            int userId = databaseManager.getUserId(username);
            if (userId == -1) {
                return new Response(ResponseStatus.ERROR, "User ID not found in database.");
            }

            switch (command) {


                case "add":
                    Movie movie = (Movie) request.getArgument();
                    movie.setOwner(username);

                    boolean isAdded = collectionManager.add(movie, userId);
                    if (isAdded) return new Response(ResponseStatus.OK, "New Movie added to collection.");
                    else return new Response(ResponseStatus.ERROR, "Failed to add movie to database.");

                case "addIfMin":
                    Movie movieToAdd = (Movie) request.getArgument();
                    movieToAdd.setOwner(username);

                    boolean added = collectionManager.addIfMin(movieToAdd, userId);
                    return new Response(ResponseStatus.OK, "Processed addIfMin", added);

                case "show":
                    List<Movie> movies = collectionManager.show();
                    return new Response(ResponseStatus.OK, "Success", movies);

                case "getUpdateTimestamp":
                    return new Response(ResponseStatus.OK, "Success", collectionManager.getLastUpdateTimestamp());

                case "check_id":
                    try {
                        long idToCheck = (Long) request.getArgument();
                        if (collectionManager.checkId(idToCheck)) {
                            return new Response(ResponseStatus.OK, "ID exists.");
                        } else {
                            return new Response(ResponseStatus.ERROR, "ID not found.");
                        }
                    } catch (ClassCastException e) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid ID format.");
                    }

                case "check_access":
                    try {
                        long targetId = (Long) request.getArgument();

                        if (!collectionManager.checkId(targetId)) {
                            return new Response(ResponseStatus.ERROR, "Movie not found.");
                        }

                        if (!collectionManager.checkAccess(targetId, username)) {
                            return new Response(ResponseStatus.ERROR, "Access denied: You don't own this movie.");
                        }

                        return new Response(ResponseStatus.OK, "Access granted.");
                    } catch (ClassCastException e) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid ID.");
                    }

                case "removeById":
                    try {
                        long idToRemove = (Long) request.getArgument();

                        if (!collectionManager.checkId(idToRemove)) {
                            return new Response(ResponseStatus.ERROR, "Error: Movie with ID " + idToRemove + " does not exist.");
                        }

                        boolean removed = collectionManager.removeById(idToRemove, userId);
                        if (removed) {
                            return new Response(ResponseStatus.OK, "Movie deleted successfully.");
                        } else {
                            return new Response(ResponseStatus.ERROR, "Permission denied: You are not the owner of this movie.");
                        }
                    } catch (ClassCastException e) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid ID format.");
                    }

                case "update":
                    try {
                        Movie trojanHorse = (Movie) request.getArgument();
                        trojanHorse.setOwner(username);

                        if (!collectionManager.checkId(trojanHorse.getId())) {
                            return new Response(ResponseStatus.ERROR, "Error: Movie with ID " + trojanHorse.getId() + " does not exist.");
                        }

                        boolean updated = collectionManager.update(trojanHorse, userId);
                        if (updated) {
                            return new Response(ResponseStatus.OK, "Movie updated successfully.");
                        } else {
                            return new Response(ResponseStatus.ERROR, "Permission denied: You cannot edit someone else's movie.");
                        }
                    } catch (ClassCastException e) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid update data received.");
                    }

                case "removeGreater":
                    try {
                        Movie dummyMovie = (Movie) request.getArgument();
                        int moviesRemoved = collectionManager.removeGreater(dummyMovie, userId, username);
                        return new Response(ResponseStatus.OK, "Removed " + moviesRemoved + " of your movies.", moviesRemoved);
                    } catch (ClassCastException cce) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid movie data received.");
                    }

                case "removeLower":
                    try {
                        Movie dummyMovie = (Movie) request.getArgument();
                        int moviesRemoved = collectionManager.removeLower(dummyMovie, userId, username);
                        return new Response(ResponseStatus.OK, "Removed " + moviesRemoved + " of your movies.", moviesRemoved);
                    } catch (ClassCastException cce) {
                        return new Response(ResponseStatus.WRONG_ARGUMENT, "Invalid movie data received.");
                    }

                case "clear":
                    int clearedCount = collectionManager.clear(userId, username);
                    return new Response(ResponseStatus.OK, "Success", clearedCount);

                case "printAscending":
                    List<Movie> ascendingMovies = collectionManager.printAscending();
                    return new Response(ResponseStatus.OK, "Success", ascendingMovies);

                case "minByOscarsCount":
                    Movie minMovie = collectionManager.minByOscarsCount();
                    if (minMovie == null) return new Response(ResponseStatus.ERROR, "Collection is empty.");
                    else return new Response(ResponseStatus.OK, "Success", minMovie);

                case "filterStartsWithName":
                    String prefix = (String) request.getArgument();
                    List<Movie> filteredMovies = collectionManager.filterStartsWithName(prefix);
                    return new Response(ResponseStatus.OK, "Success", filteredMovies);

                case "info":
                    String info = collectionManager.info();
                    return new Response(ResponseStatus.OK, "Success", info);

                case "get_active_users":
                    long currentTime = System.currentTimeMillis();
                    activeUsersMap.entrySet().removeIf(entry -> currentTime - entry.getValue() > 1000);

                    int currentOnline = activeUsersMap.size();
                    return new Response(ResponseStatus.OK, "Success", currentOnline);

                default:
                    return new Response(ResponseStatus.ERROR, "Error: Unknown command '" + request.getCommandName() + "'");}
        } catch (Exception e) {
            return new Response(ResponseStatus.ERROR, "Server Error: " + e.getMessage());
        }
    }

    private boolean isValidPassword(String password) {
        if (password == null) return false;
        // (?=.*[A-Z])     - At least one uppercase
        // (?=.*\\d)       - At least one digit
        // (?=.*[!@$])     - At least one special char
        // .{8,}           - At least 8 characters long
        return password.matches("(?=.*[A-Z])(?=.*\\d)(?=.*[!@$]).{8,}");
    }

}
