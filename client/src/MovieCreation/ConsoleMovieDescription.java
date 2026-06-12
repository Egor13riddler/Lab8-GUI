package MovieCreation;

import MovieValidation.MovieValidator;
import MovieValidation.ValidationException;

import java.util.Arrays;
import java.util.Scanner;
import Model.*;


public class ConsoleMovieDescription implements MovieDescriptionProvider {

    private Scanner sc = new Scanner(System.in);


    public void resetScanner() {
        this.sc = new Scanner(System.in);
    }

    @Override
    public String askName() {
        System.out.println("Enter movie name.");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkNameParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    @Override
    public Coordinates askCoordinates() {
        System.out.println("Enter the coordinates.");
        int x = askX_Coordinate();
        float y = askY_Coordinate();
        return new Coordinates(x, y);
    }

    private Integer askX_Coordinate() {
        System.out.println("Enter X coordinate:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkXCoordinateParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    private Float askY_Coordinate() {
        System.out.println("Enter Y coordinate:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkYCoordinateParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    @Override
    public int askOscarsCount() {
        System.out.println("Oscar count:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkOscarCountParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    @Override
    public Integer askLength() {
        System.out.println("Movie length:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkLengthParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    @Override
    public MovieGenre askMovieGenre() {
        System.out.println("Movie genre:");
        System.out.println(Arrays.toString(MovieGenre.values()));
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkMovieGenreParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage());
            }
        }
    }

    @Override
    public MpaaRating askMpaaRating() {
        System.out.println("Mpaa rating:");
        System.out.println(Arrays.toString(MpaaRating.values()));
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkMpaaRatingParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage());
            }
        }
    }

    @Override
    public Person askPerson() {
        System.out.println("Enter operator info.");
        String name = askPersonName();
        String passportId = askPassportId();
        EyeColor eyeColor = askPersonEyeColor();
        HairColor hairColor = askPersonHairColor();
        return new Person(name, passportId, eyeColor, hairColor);
    }

    private String askPersonName() {
        System.out.println("Enter operator's name:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkNameParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    private String askPassportId() {
        System.out.println("Passport ID:");
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkPassportIdParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage() + ":");
            }
        }
    }

    private EyeColor askPersonEyeColor() {
        System.out.println("Eye color:");
        System.out.println(Arrays.toString(EyeColor.values()));
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkEyeColorParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage());
            }
        }
    }

    private HairColor askPersonHairColor() {
        System.out.println("Hair color:");
        System.out.println(Arrays.toString(HairColor.values()));
        while (true) {
            String line = sc.nextLine().trim();
            try {
                return MovieValidator.checkHairColorParsing(line);
            } catch (ValidationException iae) {
                System.out.println(iae.getMessage());
            }
        }
    }
}