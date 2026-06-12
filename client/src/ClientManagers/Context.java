package ClientManagers;

import Managers.CollectionManager;
import MovieCreation.MovieDescriptionProvider;
import OutputtingMessages.OutputProvider;

/**
 * Encapsulates the global state of the application.
 * Acts as a centralized hub for managers and providers, passing dependencies
 * to commands dynamically.
 */
public class Context {

    private final CollectionManager collectionManager;
    private final CommandManager commandManager;
    private MovieDescriptionProvider movieDescriptionProvider;
    private OutputProvider outputProvider;

    /**
     * Constructs a new application Managers.Context.
     *
     * @param collectionManager        The manager handling the movie data.
     * @param movieDescriptionProvider The provider for user/script input.
     * @param outputProvider           The provider for console/script output.
     * @param commandManager           The manager handling command execution.
     */
    public Context(CollectionManager collectionManager, MovieDescriptionProvider movieDescriptionProvider,
                   OutputProvider outputProvider, CommandManager commandManager){
        this.collectionManager = collectionManager;
        this.movieDescriptionProvider = movieDescriptionProvider;
        this.outputProvider = outputProvider;
        this.commandManager = commandManager;
    }

    public CollectionManager getCollectionManager() {
        return collectionManager;
    }

    public MovieDescriptionProvider getMovieDescriptionProvider() {
        return movieDescriptionProvider;
    }

    public OutputProvider getOutputProvider() {
        return outputProvider;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public void setOutputProvider(OutputProvider outputProvider) {
        this.outputProvider = outputProvider;
    }

    public void setMovieDescriptionProvider(MovieDescriptionProvider movieDescriptionProvider){
        this.movieDescriptionProvider = movieDescriptionProvider;
    }
}
