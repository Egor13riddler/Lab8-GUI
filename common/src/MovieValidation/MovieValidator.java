package MovieValidation;

import Model.MovieGenre;
import Model.MpaaRating;
import Model.Person;
import Model.HairColor;
import Model.EyeColor;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Utility class containing static methods to validate string inputs.
 * Ensures data conforms strictly to the requirements before being assigned to models.
 */
public final class MovieValidator {

    /** Private constructor to prevent instantiation of utility class. */
    private MovieValidator() {
        throw new UnsupportedOperationException("No, no, don't touch me there, this is my No No Square");
    }

    /**
     * Validates a movie or person's name.
     * @param parsedLine The raw string input.
     * @return The trimmed name.
     * @throws ValidationException If the name is null or empty.
     */
    public static String checkNameParsing(String parsedLine) throws ValidationException {
        if (parsedLine == null || parsedLine.trim().isEmpty()) {
            throw new ValidationException("Name cannot be empty.");
        }

        if (parsedLine.contains(",")) {
            throw new ValidationException("Name cannot contain commas to protect CSV integrity.");
        }

        return parsedLine.trim();
    }

    /**
     * Validates the X coordinate.
     * @param parsedLine The raw string input.
     * @return The parsed Integer.
     * @throws ValidationException If the input is not a valid integer.
     */
    public static Integer checkXCoordinateParsing(String parsedLine) throws ValidationException {
        try {
            return Integer.parseInt(parsedLine);
        } catch (NumberFormatException nfe) {
            throw new ValidationException("X coordinate should be an integral number");
        }
    }

    /**
     * Validates the Y coordinate.
     * @param parsedLine The raw string input.
     * @return The parsed Float.
     * @throws ValidationException If the input is not a valid float.
     */
    public static Float checkYCoordinateParsing(String parsedLine) throws ValidationException {
        try {
            return Float.parseFloat(parsedLine);
        } catch (NumberFormatException nfe) {
            throw new ValidationException("Y coordinate should be a floating point number");
        }
    }

    /**
     * Validates the Oscar count.
     * @param parsedLine The raw string input.
     * @return The parsed positive integer.
     * @throws ValidationException If the input is not a positive integer.
     */
    public static Integer checkOscarCountParsing(String parsedLine) throws ValidationException {
        try {
            int oscarsCount = Integer.parseInt(parsedLine);
            if (oscarsCount > 0) return oscarsCount;
            else {
                throw new ValidationException("The Oscar count should be positive");
            }
        } catch (NumberFormatException nfe){
            throw new ValidationException("The Oscar count should be a positive integer");
        }
    }

    /**
     * Validates the movie length.
     * @param parsedLine The raw string input.
     * @return The parsed positive integer.
     * @throws ValidationException If the input is not a positive integer.
     */
    public static Integer checkLengthParsing(String parsedLine) throws ValidationException {
        try {
            int length = Integer.parseInt(parsedLine);
            if (length > 0) return length;
            else {
                throw new ValidationException("The movie length has to be positive");
            }
        } catch (NumberFormatException nfe) {
            throw new ValidationException("The movie length has to be a positive integer");
        }
    }

    /**
     * Validates the movie genre.
     * @param parsedLine The raw string input.
     * @return The matching MovieGenre enum, or null if left empty.
     * @throws ValidationException If the input does not match any genre.
     */
    public static MovieGenre checkMovieGenreParsing(String parsedLine) throws ValidationException {
        if (parsedLine.trim().isEmpty()) return null;
        try {
            return MovieGenre.valueOf(parsedLine.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Not an available genre.\nPick from these: "
                    + Arrays.toString(MovieGenre.values()));
        }
    }

    /**
     * Validates the MPAA rating.
     * @param parsedLine The raw string input.
     * @return The matching MpaaRating enum.
     * @throws ValidationException If the input does not match any rating.
     */
    public static MpaaRating checkMpaaRatingParsing(String parsedLine) throws ValidationException {
        try {
            return MpaaRating.valueOf(parsedLine.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Not an available mpaa rating.\nPick from these: "
                    + Arrays.toString(MpaaRating.values()));
        }
    }

    /**
     * Validates the Passport ID.
     * @param parsedLine The raw string input.
     * @return The validated passport string, or null if empty.
     * @throws ValidationException If it exceeds 39 characters or is already taken.
     */
    public static String checkPassportIdParsing(String parsedLine) throws ValidationException {
        if (parsedLine.trim().isEmpty()) {
            return null;
        }
        if (parsedLine.length() > 39) {
            throw new ValidationException("Passport ID cannot be longer than 39 characters");
        }
//        if (Person.isPassportTaken(parsedLine)) {
//            throw new ValidationException("This passport ID is already taken by another Person");
//        }
        return parsedLine;
    }

    /**
     * Validates the Eye Color.
     * @param parsedLine The raw string input.
     * @return The matching EyeColor enum, or null if empty.
     * @throws ValidationException If the input does not match any color.
     */
    public static EyeColor checkEyeColorParsing(String parsedLine) throws ValidationException {
        if (parsedLine.trim().isEmpty()) return null;
        try {
            return EyeColor.valueOf(parsedLine.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid Eye Color. Pick from: " + java.util.Arrays.toString(EyeColor.values()));
        }
    }

    /**
     * Validates the Hair Color.
     * @param parsedLine The raw string input.
     * @return The matching HairColor enum, or null if empty.
     * @throws ValidationException If the input does not match any color.
     */
    public static HairColor checkHairColorParsing(String parsedLine) throws ValidationException {
        if (parsedLine.trim().isEmpty()) return null;
        try {
            return HairColor.valueOf(parsedLine.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid Hair Color. Pick from: " + java.util.Arrays.toString(HairColor.values()));
        }
    }

    /**
     * Validates the Movie ID.
     * @param parsedLine The raw string input.
     * @return The parsed positive ID.
     * @throws ValidationException If the ID is invalid or negative.
     */
    public static Long checkIdParsing(String parsedLine) throws ValidationException {
        try {
            long id = Long.parseLong(parsedLine);
            if (id > 0) return id;
            else throw new ValidationException("ID must be a positive number");
        } catch (NumberFormatException e) {
            throw new ValidationException("ID must be a valid integer");
        }
    }

    /**
     * Validates the creation date string.
     * @param parsedLine The raw string input.
     * @return The parsed LocalDateTime.
     * @throws ValidationException If the format is invalid.
     */
    public static LocalDateTime checkCreationDateParsing(String parsedLine) {
        try {
            return java.time.LocalDateTime.parse(parsedLine);
        } catch (java.time.format.DateTimeParseException e) {
            throw new ValidationException("Wrong format on creation date");
        }
    }
}