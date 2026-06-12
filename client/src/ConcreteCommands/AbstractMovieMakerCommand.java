package ConcreteCommands;

import MovieCreation.MovieDescriptionProvider;
import Model.Movie;

/**
 * Base abstract class for commands that require the construction of a new Movie.
 */
public abstract class AbstractMovieMakerCommand extends AbstractCommand {

    public AbstractMovieMakerCommand(String name, String description){
        super(name, description);
    }

    /**
     * Guides the application through the step-by-step creation of a Movie via a provider.
     *
     * @param provider The input provider (Console or Script).
     * @return A fully constructed Movie object.
     */
    protected Movie createMovie(MovieDescriptionProvider provider){
        return new Movie.Builder()
                .id()
                .name(provider.askName())
                .coordinates(provider.askCoordinates())
                .oscars(provider.askOscarsCount())
                .length(provider.askLength())
                .genre(provider.askMovieGenre())
                .rating(provider.askMpaaRating())
                .operator(provider.askPerson())
                .creationDate()
                .build();
    }
}
