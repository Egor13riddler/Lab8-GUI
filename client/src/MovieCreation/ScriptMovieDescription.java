package MovieCreation;

import Model.*;
import MovieValidation.MovieValidator;

import java.util.Scanner;

/**
 * Script-based implementation of MovieDescriptionProvider.
 * Reads data sequentially from a preloaded file scanner. If any input is invalid,
 * it immediately throws the exception up the chain.
 */
public class ScriptMovieDescription implements MovieDescriptionProvider{

    private final Scanner sc;

    /**
     * Constructs a ScriptMovieDescription linked to a specific file scanner.
     * @param scanner The scanner reading the target script file.
     */
    public ScriptMovieDescription(Scanner scanner){
        sc = scanner;
    }

    @Override
    public String askName() {
        String line = sc.nextLine().trim();
        return MovieValidator.checkNameParsing(line);
    }

    @Override
    public Coordinates askCoordinates() {
        int x = askX_Coordinate();
        float y = askY_Coordinate();
        return new Coordinates(x,y);
    }

    private Integer askX_Coordinate(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkXCoordinateParsing(line);
    }

    private Float askY_Coordinate(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkYCoordinateParsing(line);
    }

    @Override
    public int askOscarsCount() {
        String line = sc.nextLine().trim();
        return MovieValidator.checkOscarCountParsing(line);
    }

    @Override
    public Integer askLength() {
        String line = sc.nextLine().trim();
        return MovieValidator.checkLengthParsing(line);
    }

    @Override
    public MovieGenre askMovieGenre(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkMovieGenreParsing(line);
    }

    @Override
    public MpaaRating askMpaaRating(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkMpaaRatingParsing(line);
    }

    @Override
    public Person askPerson() {
        String name = askPersonName();
        String passportId = askPassportId();
        EyeColor eyeColor = askPersonEyeColor();
        HairColor hairColor = askPersonHairColor();
        return new Person(name, passportId, eyeColor, hairColor);
    }

    private String askPersonName(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkNameParsing(line);
    }

    private String askPassportId(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkPassportIdParsing(line);
    }

    private EyeColor askPersonEyeColor(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkEyeColorParsing(line);
    }

    private HairColor askPersonHairColor(){
        String line = sc.nextLine().trim();
        return MovieValidator.checkHairColorParsing(line);
    }


}
