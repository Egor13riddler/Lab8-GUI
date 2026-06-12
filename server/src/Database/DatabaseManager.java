package Database;

import Model.*;

import java.sql.*;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");



    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


    public void testConnection() {
        logger.info("Connection attempt to DB " + URL + " ...");
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                logger.info("Success! Connection with PostgreSQL established.");
            }
        } catch (SQLException e) {
            logger.severe("Error! Connection failed: " + e.getMessage());
        }
    }

    public Set<Movie> loadCollection() {
        Set<Movie> collection = Collections.synchronizedSet(new LinkedHashSet<>());

        String sql = "SELECT m.id AS movie_id, m.name AS movie_name, m.creation_date, m.oscars_count, m.length, m.genre, m.rating, " +
                "c.coord_x, c.coord_y, " +
                "o.name AS op_name, o.passport_id, o.eye_color, o.hair_color, " +
                "u.username AS owner_name " +
                "FROM movies m " +
                "JOIN coordinates c ON m.coordinates_id = c.id " +
                "JOIN operators o ON m.operator_id = o.id " +
                "JOIN users u ON m.owner_id = u.id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Coordinates coords = new Coordinates(
                        rs.getInt("coord_x"),
                        (float) rs.getDouble("coord_y")
                );

                Person operator = new Person(
                        rs.getString("op_name"),
                        rs.getString("passport_id"),
                        parseEyeColor(rs.getString("eye_color")),
                        parseHairColor(rs.getString("hair_color"))
                );

                Movie movie = new Movie.Builder()
                        .name(rs.getString("movie_name"))
                        .coordinates(coords)
                        .oscars(rs.getInt("oscars_count"))
                        .length(rs.getInt("length"))
                        .genre(parseGenre(rs.getString("genre")))
                        .rating(parseRating(rs.getString("rating")))
                        .operator(operator)
                        .build();



                movie.setId((long) rs.getInt("movie_id"));
                movie.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());

                movie.setOwner(rs.getString("owner_name"));

                collection.add(movie);
            }
            System.out.println("Collection successfully loaded from the database. Number of elements: " + collection.size());

        } catch (SQLException e) {
            System.err.println("Error loading collection from the database:" + e.getMessage());
        }

        return collection;
    }

    public boolean authenticateUser(String username, String password) {
        if (username == null || password == null) return false;

        String sql = "SELECT password_hash, salt FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String dbHash = rs.getString("password_hash");
                String salt = rs.getString("salt");

                String calculatedHash = PasswordHandler.hashPassword(password, salt);
                return dbHash.equals(calculatedHash);
            }
        } catch (SQLException e) {
            System.err.println("Error while authenticating: " + e.getMessage());
        }
        return false;
    }



    public boolean registerUser(String username, String password) {
        String salt = PasswordHandler.generateSalt();
        String hash = PasswordHandler.hashPassword(password, salt);

        String sql = "INSERT INTO users (username, password_hash, salt) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hash);
            pstmt.setString(3, salt);

            pstmt.executeUpdate();
            System.out.println("User " + username + " successfully registered!");
            return true;

        } catch (SQLException e) {
            System.out.println("Registration error: user with login " + username + " already exists.");
            return false;
        }
    }

    public int getUserId(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Error while obtaining user ID: " + e.getMessage());
        }
        return -1;
    }

    public boolean insertMovie(Movie movie, int ownerId) {
        String sql = "INSERT INTO movies (name, oscars_count, length, genre, rating, coordinates_id, operator_id, owner_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, creation_date";

        try (Connection conn = getConnection()) {
            int coordsId = insertCoordinates(conn, movie.getCoordinates());
            int operatorId = insertOperator(conn, movie.getOperator());

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, movie.getName());
                pstmt.setInt(2, movie.getOscarsCount());
                pstmt.setInt(3,movie.getLength());

                if (movie.getGenre() != null) {
                    pstmt.setObject(4, movie.getGenre().name().toLowerCase(), java.sql.Types.OTHER);
                } else {
                    pstmt.setNull(4, java.sql.Types.OTHER);
                }

                pstmt.setObject(5, movie.getRating().name().toLowerCase(), java.sql.Types.OTHER);

                pstmt.setInt(6, coordsId);
                pstmt.setInt(7, operatorId);
                pstmt.setInt(8, ownerId);

                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    movie.setId((long) rs.getInt("id"));
                    movie.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());

                    System.out.println("Movie '" + movie.getName() + "' successfully added to DB!");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error while saving movie to database: " + e.getMessage());
        }
        return false;
    }

    private int insertCoordinates(Connection conn, Coordinates coord) throws SQLException {
        String sql = "INSERT INTO coordinates (coord_x, coord_y) VALUES (?, ?) RETURNING id";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, coord.getX());
            pstmt.setDouble(2, coord.getY());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("Error while obtaining Coordinate IDs");
        }
    }

    private int insertOperator(Connection conn, Person operator) throws SQLException {
        String sql = "INSERT INTO operators (name, passport_id, eye_color, hair_color) VALUES (?, ?, ?, ?) RETURNING id";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operator.getName());
            pstmt.setString(2, operator.getPassportId());

            if (operator.getEyeColor() != null) {
                pstmt.setObject(3, operator.getEyeColor().name().toLowerCase(), java.sql.Types.OTHER);
            } else {
                pstmt.setNull(3, java.sql.Types.OTHER);
            }

            if (operator.getHairColor() != null) {
                pstmt.setObject(4, operator.getHairColor().name().toLowerCase(), java.sql.Types.OTHER);
            } else {
                pstmt.setNull(4, java.sql.Types.OTHER);
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("Wasn't successful at obtaining operator ID");
        }
    }
    private MovieGenre parseGenre(String str) {
        if (str == null) return null;
        return MovieGenre.valueOf(str.toUpperCase());
    }

    private EyeColor parseEyeColor(String str) {
        if (str == null) return null;
        return EyeColor.valueOf(str.toUpperCase());
    }

    private HairColor parseHairColor(String str) {
        if (str == null) return null;
        return HairColor.valueOf(str.toUpperCase());
    }

    private MpaaRating parseRating(String str) {
        if (str == null) return null;
        return MpaaRating.valueOf(str.toUpperCase());
    }
    public int clearUserMovies(int ownerId) {
        String sql = "DELETE FROM movies WHERE owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ownerId);
            return pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Clearing error: " + e.getMessage());
        }
        return 0;
    }
    public boolean deleteMovie(long id, int ownerId) {
        String sql = "DELETE FROM movies WHERE id = ? AND owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.setInt(2, ownerId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Deletion error: " + e.getMessage());
        }
        return false;
    }
    public int removeGreater(Movie movie, int ownerId) {
        String sql = "DELETE FROM movies WHERE oscars_count > ? AND owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, movie.getOscarsCount());
            pstmt.setInt(2, ownerId);
            return pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("removeGreater operation error: " + e.getMessage());
        }
        return 0;
    }

    public int removeLower(Movie movie, int ownerId) {
        String sql = "DELETE FROM movies WHERE oscars_count < ? AND owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, movie.getOscarsCount());
            pstmt.setInt(2, ownerId);
            return pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("removeLower operation error: " + e.getMessage());
        }
        return 0;
    }
    public boolean updateMovie(Movie movie, int ownerId) {
        String updateMovieSql = "UPDATE movies SET name=?, oscars_count=?, genre=?, rating=? " +
                "WHERE id=? AND owner_id=? RETURNING coordinates_id, operator_id";

        Connection conn = null;
        try {
            conn = getConnection();
            // 1. НАЧАЛО ТРАНЗАКЦИИ: Отключаем автоматическое сохранение каждого запроса
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(updateMovieSql)) {
                pstmt.setString(1, movie.getName());
                pstmt.setInt(2, movie.getOscarsCount());

                if (movie.getGenre() != null) pstmt.setObject(3, movie.getGenre().name().toLowerCase(), java.sql.Types.OTHER);
                else pstmt.setNull(3, java.sql.Types.OTHER);

                pstmt.setObject(4, movie.getRating().name().toLowerCase(), java.sql.Types.OTHER);
                pstmt.setLong(5, movie.getId());
                pstmt.setInt(6, ownerId);

                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    int coordsId = rs.getInt("coordinates_id");
                    int operatorId = rs.getInt("operator_id");

                    // Если методы ниже выбросят SQLException (например, паспорт не уникален),
                    // мы улетим в блок catch, и ничего из этого не сохранится.
                    updateCoordinates(conn, coordsId, movie.getCoordinates());
                    updateOperator(conn, operatorId, movie.getOperator());

                    // 2. УСПЕХ: Сохраняем все три запроса разом
                    conn.commit();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error while updating movie: " + e.getMessage());
            if (conn != null) {
                try {
                    // 3. ОТКАТ: Если где-то произошла ошибка, отменяем вообще всё
                    conn.rollback();
                    System.err.println("Transaction rolled back. No partial data saved.");
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    // Возвращаем настройки соединения на место и закрываем его
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Failed to restore/close connection: " + e.getMessage());
                }
            }
        }
        return false;
    }

    private void updateCoordinates(Connection conn, int coordsId, Coordinates coord) throws SQLException {
        String sql = "UPDATE coordinates SET coord_x=?, coord_y=? WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, coord.getX());
            pstmt.setDouble(2, coord.getY());
            pstmt.setInt(3, coordsId);
            pstmt.executeUpdate();
        }
    }

    private void updateOperator(Connection conn, int operatorId, Person operator) throws SQLException {
        String sql = "UPDATE operators SET name=?, passport_id=?, eye_color=?, hair_color=? WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, operator.getName());
            pstmt.setString(2, operator.getPassportId());

            if (operator.getEyeColor() != null) pstmt.setObject(3, operator.getEyeColor().name().toLowerCase(), java.sql.Types.OTHER);
            else pstmt.setNull(3, java.sql.Types.OTHER);

            if (operator.getHairColor() != null) pstmt.setObject(4, operator.getHairColor().name().toLowerCase(), java.sql.Types.OTHER);
            else pstmt.setNull(4, java.sql.Types.OTHER);

            pstmt.setInt(5, operatorId);
            pstmt.executeUpdate();
        }
    }
}
