package MovieCreation;

import Model.Coordinates;
import Model.MovieGenre;
import Model.MpaaRating;
import Model.Person;

/**
 * Defines the contract for providing raw data to build a Movie object.
 * Implementations can source this data from different places (e.g., Console, Script).
 */
public interface MovieDescriptionProvider {

    String askName();
    Coordinates askCoordinates();
    int askOscarsCount();
    Integer askLength();
    MovieGenre askMovieGenre();
    MpaaRating askMpaaRating();
    Person askPerson();

}
